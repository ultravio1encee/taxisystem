import java.util.*;
import java.util.concurrent.*;
public class TaxiSystem {
    static final int kolvo_taxi=3;
    // очередь заказов BlockingQueue автоматически блокирует поток,
    // если пытаться взять заказ из пустой очереди
    static final BlockingQueue<Zakaz> ochered_zakazov=new LinkedBlockingQueue<>();
    static final List<TaxiVehicle> all_taxis=Collections.synchronizedList(new ArrayList<>());
    public static void main(String[] args) throws InterruptedException {
        System.out.println("Таксопарк запущен");
        for (int i=1; i<=kolvo_taxi; i++) {
            TaxiVehicle t=new TaxiVehicle("Такси-" + i);
            all_taxis.add(t);
            t.start();
        }
        Thread dispatcher=new Thread(()->{
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    Zakaz zak=ochered_zakazov.take();
                    System.out.println("[Диспетчер] Увидел новый " + zak + ". Ищу машину...");
                    boolean naznacheno=false;
                    while (!naznacheno) {
                        TaxiVehicle bestTaxi=null;
                        double minD=Double.MAX_VALUE;
                        List<TaxiVehicle> copy;
                        synchronized (all_taxis) {
                            copy=new ArrayList<>(all_taxis);
                        }
                        // ищем ближайшее свободное такси
                        for (TaxiVehicle t:copy) {
                            synchronized (t) {
                                if ("free".equals(t.status)) {
                                    double d=Math.sqrt(Math.pow(t.posX-zak.x1, 2)+Math.pow(t.posY-zak.y1, 2));
                                    if (d<minD) {
                                        minD=d;
                                        bestTaxi=t;
                                    }
                                }
                            }
                        }
                        if (bestTaxi!=null) {
                            synchronized (bestTaxi) {
                                bestTaxi.status="busy";
                                bestTaxi.currentZakaz=zak;
                                System.out.println("[Диспетчер] Назначил " + zak.id+" на " + bestTaxi.taxiName);
                                naznacheno=true;
                            }
                        } else {
                            Thread.sleep(1000); 
                        }
                    }
                }
            } catch (InterruptedException e) {
            }
        });
        dispatcher.setDaemon(true);
        dispatcher.start();
        // создаёт новые заказы каждые 2–5 секунд
        Thread generator=new Thread(() -> {
            Random r=new Random();
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    Thread.sleep(r.nextInt(3000)+2000);
                    Zakaz z=new Zakaz(r.nextInt(11), r.nextInt(11), r.nextInt(11), r.nextInt(11));
                    System.out.println("[Клиент] Вызвал такси: "+z);
                    ochered_zakazov.put(z);
                }
            } catch (InterruptedException e) {
            }
        });
        generator.setDaemon(true);
        generator.start();
        // каждые 10 секунд выводит отчет сколько такси свободно/занято,
        // сколько заказов в очереди, и все ли такси находятся рядом друг с другом
        Thread monitor=new Thread(()->{
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    Thread.sleep(10000);
                    int free=0, busy=0;
                    List<TaxiVehicle> copy;
                    synchronized (all_taxis) {
                        copy=new ArrayList<>(all_taxis);
                    }
                    for (TaxiVehicle t:copy) {
                        synchronized (t) {
                            if ("free".equals(t.status)) free++;
                            else busy++;
                        }
                    }
                    System.out.println("\n[Монитор] Свободных: " + free + ", Занятых: " + busy +
                            " | Очередь: " + ochered_zakazov.size() + " заказов");
                    boolean vseRyadom=true;
                    for (int i=0; i<copy.size(); i++) {
                        for (int j=i+1; j<copy.size(); j++) {
                            double dist=Math.sqrt(
                                    Math.pow(copy.get(i).posX-copy.get(j).posX, 2) +
                                            Math.pow(copy.get(i).posY-copy.get(j).posY, 2)
                            );
                            if (dist>2.0) {
                                vseRyadom=false;
                                break;
                            }
                        }
                        if (!vseRyadom) break;
                    }
                    if (vseRyadom&&copy.size() > 1) {
                        System.out.println("[Монитор] Все такси рядом");
                    }
                }
            } catch (InterruptedException e) {
            }
        });
        monitor.setDaemon(true);
        monitor.start();
        Thread.sleep(90_000);
        System.out.println("\n Завершение работы");
    }
}