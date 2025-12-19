import java.util.Date;
import java.util.Random;
class Zakaz {
    int id;
    int x1, y1, x2, y2;
    String timestamp; // время создания — обязательно по ТЗ
    public Zakaz(int x1, int y1, int x2, int y2) {
        this.id=new Random().nextInt(900) + 100;
        this.x1=x1;
        this.y1=y1;
        this.x2=x2;
        this.y2=y2;
        this.timestamp = new Date().toString(); // timestamp как строка — сойдёт
    }
    @Override
    public String toString() {
        return "Заказ №" + id + " ([" + x1 + "," + y1 + "] -> [" + x2 + "," + y2 + "])";
    }
}