import java.awt.*;
import java.awt.event.*;
import java.io.*;
import javax.imageio.ImageIO;
import javax.swing.*;

/* Приложение ООО «ПромМонтаж»: анимация монтажа оборудования.
   Картинки logo.jpg, detail.jpg, finished.jpg — в папке src. */
public class PromMontazhApp extends JFrame {
    private static final int DETAIL_SIZE = 100; // размер детали
    private static final int FINISH_SIZE = 260; // размер финала
    private static PromMontazhApp app;
    private static long lastFrameTime;
    private static Image logo, detail, finished;
    private static float detailLeft = 200;
    private static float detailTop = -100;
    private static float detailSpeed = 150;
    private static int readiness = 0;           // готовность, %

    public static void main(String[] args) throws IOException {
        logo = loadImage("logo.jpg");
        detail = loadImage("detail.jpg");
        finished = loadImage("finished.jpg");
        app = new PromMontazhApp();
        app.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        app.setLocation(200, 50);
        app.setSize(900, 600);
        app.setResizable(false);
        app.setTitle("ПромМонтаж — Готовность заказа: 0%");
        lastFrameTime = System.nanoTime();
        GameField field = new GameField();
        field.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (readiness >= 100) return;   // заказ готов
                int x = e.getX();
                int y = e.getY();
                boolean hit = x >= detailLeft && x <= detailLeft + DETAIL_SIZE
                        && y >= detailTop && y <= detailTop + DETAIL_SIZE;
                if (hit) {
                    detailTop = -100;
                    detailLeft = (int) (Math.random()
                            * (field.getWidth() - DETAIL_SIZE));
                    detailSpeed += 10;
                    readiness += 10;            // деталь смонтирована: +10%
                    app.setTitle("ПромМонтаж — Готовность заказа: "
                            + readiness + "%");
                }
            }
        });
        app.add(field);
        app.setVisible(true);
    }

    // Загрузка картинки: из папки с классом или из папки проекта
    private static Image loadImage(String name) throws IOException {
        InputStream in = PromMontazhApp.class.getResourceAsStream(name);
        if (in != null) return ImageIO.read(in);
        File file = new File(name);
        if (file.exists()) return ImageIO.read(file);
        throw new IOException("Не найден файл " + name);
    }

    private static void onRepaint(Graphics g) {
        long currentTime = System.nanoTime();
        float deltaTime = (currentTime - lastFrameTime) * 0.000000001f;
        lastFrameTime = currentTime;
        // Шапка: логотип и название компании
        g.drawImage(logo, 10, 10, 120, 120, null);
        g.setColor(new Color(20, 60, 130));
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.drawString("ООО «ПромМонтаж» — производство и монтаж"
                + " промышленного оборудования", 150, 50);
        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g.setColor(Color.DARK_GRAY);
        g.drawString("Кликайте по падающей детали, чтобы смонтировать"
                + " её и повысить готовность заказа", 150, 80);
        // Индикатор готовности заказа
        g.setColor(Color.LIGHT_GRAY);
        g.fillRect(150, 100, 400, 20);
        g.setColor(new Color(76, 175, 80));
        g.fillRect(150, 100, 4 * readiness, 20);
        g.setColor(Color.DARK_GRAY);
        g.drawRect(150, 100, 400, 20);
        g.drawString("Готовность: " + readiness + "%", 560, 115);
        if (readiness >= 100) {                 // финал: заказ готов
            g.drawImage(finished, 320, 170, FINISH_SIZE, FINISH_SIZE, null);
            g.setFont(new Font("SansSerif", Font.BOLD, 20));
            g.setColor(new Color(46, 125, 50));
            g.drawString("Монтаж завершён! Заказ готов.", 300, 460);
            return;
        }
        // Падающая деталь оборудования
        detailTop = detailTop + detailSpeed * deltaTime;
        g.drawImage(detail, (int) detailLeft, (int) detailTop,
                DETAIL_SIZE, DETAIL_SIZE, null);
        if (detailTop > app.getHeight()) {      // деталь пропущена
            g.setFont(new Font("SansSerif", Font.BOLD, 20));
            g.setColor(new Color(200, 40, 40));
            g.drawString("Деталь пропущена! Монтаж остановлен на "
                    + readiness + "%", 220, 330);
        }
    }
    

    private static class GameField extends JPanel {
        GameField() {
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            onRepaint(g);
            repaint();
        }
    }
}
