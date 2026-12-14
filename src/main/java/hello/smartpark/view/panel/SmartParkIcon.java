package hello.smartpark.view.panel;

import java.awt.*;
import java.awt.geom.*;
import javax.swing.Icon;

public class SmartParkIcon implements Icon {

    public enum Type {
        CAR, MOTORBIKE, SEARCH, ALERT_TICKET, MAP_PIN, PRICE_TAG,
        PLUS, EDIT, TRASH, REFRESH, CHECK,
        HOME, HISTORY, CHART, USERS, SETTINGS
    }

    private final Type type;
    private final int size;
    private final Color color;

    public SmartParkIcon(Type type, int size, Color color) {
        this.type = type;
        this.size = size;
        this.color = color;
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(x, y);

        double scale = size / 24.0;
        g2.scale(scale, scale);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (type) {
            case CAR -> {
                Path2D roof = new Path2D.Double();
                roof.moveTo(5, 11);
                roof.lineTo(7.5, 5.5);
                roof.quadTo(8, 4.5, 9.5, 4.5);
                roof.lineTo(14.5, 4.5);
                roof.quadTo(16, 4.5, 16.5, 5.5);
                roof.lineTo(19, 11);
                g2.draw(roof);

                // Thân xe & bánh xe dùng RoundRectangle2D.Double để hỗ trợ tọa độ thập phân
                g2.fill(new RoundRectangle2D.Double(3, 10, 18, 7, 4, 4));
                g2.fill(new RoundRectangle2D.Double(5, 16, 3.5, 3, 2, 2));
                g2.fill(new RoundRectangle2D.Double(15.5, 16, 3.5, 3, 2, 2));

                // Đèn pha
                g2.setColor(c != null ? c.getBackground() : Color.WHITE);
                g2.fill(new Ellipse2D.Double(5.5, 12, 2.5, 2.5));
                g2.fill(new Ellipse2D.Double(16, 12, 2.5, 2.5));
            }
            case MOTORBIKE -> {
                g2.drawOval(3, 13, 6, 6);
                g2.drawOval(15, 13, 6, 6);
                g2.drawLine(6, 16, 11, 10);
                g2.drawLine(11, 10, 16, 10);
                g2.drawLine(15, 7, 18, 16);
                g2.drawLine(13, 7, 17, 7);
            }
            case SEARCH -> {
                g2.drawOval(3, 3, 13, 13);
                g2.drawLine(14, 14, 20, 20);
            }
            case ALERT_TICKET -> {
                Path2D tri = new Path2D.Double();
                tri.moveTo(12, 3);
                tri.lineTo(21, 19);
                tri.lineTo(3, 19);
                tri.closePath();
                g2.draw(tri);
                g2.draw(new Line2D.Double(12, 9, 12, 13.5));
                g2.fill(new Ellipse2D.Double(11, 15.5, 2, 2));
            }
            case MAP_PIN -> {
                g2.drawOval(6, 3, 12, 12);
                g2.fillOval(10, 7, 4, 4);
                g2.drawLine(12, 15, 12, 21);
                g2.drawLine(8, 21, 16, 21);
            }
            case PRICE_TAG -> {
                Path2D tag = new Path2D.Double();
                tag.moveTo(3, 12);
                tag.lineTo(3, 4);
                tag.lineTo(11, 4);
                tag.lineTo(20, 13);
                tag.lineTo(12, 21);
                tag.closePath();
                g2.draw(tag);
                g2.fill(new Ellipse2D.Double(6.5, 7.5, 2.5, 2.5));
            }
            case PLUS -> {
                g2.drawLine(12, 5, 12, 19);
                g2.drawLine(5, 12, 19, 12);
            }
            case EDIT -> {
                g2.drawLine(14, 4, 20, 10);
                Path2D pen = new Path2D.Double();
                pen.moveTo(4, 20);
                pen.lineTo(5, 15);
                pen.lineTo(16, 4);
                pen.lineTo(20, 8);
                pen.lineTo(9, 19);
                pen.closePath();
                g2.draw(pen);
            }
            case TRASH -> {
                g2.drawLine(4, 6, 20, 6);
                g2.drawLine(9, 6, 9, 4);
                g2.drawLine(15, 6, 15, 4);
                g2.drawLine(9, 4, 15, 4);
                g2.drawRect(6, 6, 12, 14);
                g2.drawLine(10, 10, 10, 16);
                g2.drawLine(14, 10, 14, 16);
            }
            case REFRESH -> {
                g2.drawArc(4, 4, 16, 16, 45, 270);
                g2.drawLine(16, 4, 20, 4);
                g2.drawLine(20, 4, 20, 8);
            }
            case CHECK -> {
                g2.drawLine(4, 12, 9, 17);
                g2.drawLine(9, 17, 20, 6);
            }
            case HOME -> {
                Path2D house = new Path2D.Double();
                house.moveTo(3, 11);
                house.lineTo(12, 3);
                house.lineTo(21, 11);
                house.lineTo(18, 11);
                house.lineTo(18, 20);
                house.lineTo(14, 20);
                house.lineTo(14, 14);
                house.lineTo(10, 14);
                house.lineTo(10, 20);
                house.lineTo(6, 20);
                house.lineTo(6, 11);
                house.closePath();
                g2.fill(house);
            }
            case HISTORY -> {
                g2.drawRoundRect(4, 3, 16, 18, 3, 3);
                g2.drawLine(8, 8, 16, 8);
                g2.drawLine(8, 12, 16, 12);
                g2.drawLine(8, 16, 13, 16);
            }
            case CHART -> {
                g2.drawRoundRect(3, 3, 18, 18, 3, 3);
                g2.drawLine(8, 17, 8, 12);
                g2.drawLine(12, 17, 12, 8);
                g2.drawLine(16, 17, 16, 14);
            }
            case USERS -> {
                g2.fillOval(9, 5, 6, 6);
                g2.fillArc(4, 13, 16, 10, 0, 180);
            }
            case SETTINGS -> {
                g2.drawOval(8, 8, 8, 8);
                for (int i = 0; i < 8; i++) {
                    double angle = Math.toRadians(i * 45);
                    int x1 = (int) (12 + Math.cos(angle) * 6.5);
                    int y1 = (int) (12 + Math.sin(angle) * 6.5);
                    int x2 = (int) (12 + Math.cos(angle) * 9.5);
                    int y2 = (int) (12 + Math.sin(angle) * 9.5);
                    g2.drawLine(x1, y1, x2, y2);
                }
            }
        }
        g2.dispose();
    }
}