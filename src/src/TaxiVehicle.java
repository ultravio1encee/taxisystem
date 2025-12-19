import java.util.Random;
class TaxiVehicle extends Thread {
    String taxiName;
    double posX, posY;
    String status="free";
    Zakaz currentZakaz=null;
    public TaxiVehicle(String name) {
        this.taxiName=name;
        Random r=new Random();
        this.posX=r.nextInt(11);
        this.posY=r.nextInt(11);
        setDaemon(true);
    }
    @Override
    public void run() {
        Random chaos = new Random();
        while (true) {
            try {
                Zakaz task;
                synchronized (this) {
                    task=currentZakaz;
                }

                if (task!=null) {
                    double dx=task.x1 - posX;
                    double dy=task.y1 - posY;
                    double dist=Math.sqrt(dx * dx + dy * dy);
                    System.out.printf(" %s едет к клиенту. Расстояние: %.2f%n", taxiName, dist);
                    // добавляем задержку с вероятностью 15% (иногда клиент может опоздать)
                    if (chaos.nextDouble() < 0.15) {
                        System.out.println(" Клиент " + task.id + " опаздывает. " + taxiName + " ждёт 2 сек...");
                        Thread.sleep(2000);
                    }
                    long baseTime=(long)(dist*500);
                    Thread.sleep(baseTime);
                    posX=task.x1;
                    posY=task.y1;
                    System.out.printf(" %s забрал клиента %d и везет в [%d,%d]%n", taxiName, task.id, task.x2, task.y2);
                    dx=task.x2-task.x1;
                    dy=task.y2-task.y1;
                    dist=Math.sqrt(dx * dx + dy * dy);
                    baseTime=(long)(dist*500);
                    // иногда машина попадает в пробку, тогда с вер. 15% +50% времени
                    if (chaos.nextDouble()<0.15) {
                        long delay=(long)(baseTime * 0.5);
                        System.out.println(" " + taxiName + " попал в пробку. +50% времени (" + delay + " мс)");
                        Thread.sleep(delay);
                    }
                    Thread.sleep(baseTime);
                    posX=task.x2;
                    posY=task.y2;
                    //такси освобождается под блокировкой, чтобы диспетчер не назначил новый заказ в момент смены статуса
                    synchronized (this) {
                        System.out.println(" " + taxiName + " Закончил поездку. Статус: свободен.");
                        status="free";
                        currentZakaz=null;
                    }
                }
                Thread.sleep(300);
            } catch (InterruptedException e) {
                return;
            }
        }
    }
}