package hrms;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public class UIStyle {

    // Luxury Dark Enterprise Palette (AL-AZHAR)
    public static final Color BG_DARK = new Color(7, 15, 32);
    public static final Color SIDEBAR_BG = new Color(9, 19, 40);
    public static final Color CARD_BG = new Color(16, 29, 56);
    public static final Color CARD_LIGHT = new Color(22, 39, 73);
    public static final Color INPUT_BG = new Color(20, 36, 66);
    public static final Color BORDER_COLOR = new Color(46, 73, 120);

    public static final Color PRIMARY = new Color(26, 117, 255);
    public static final Color PRIMARY_HOVER = new Color(56, 145, 255);
    public static final Color CYAN_GLOW = new Color(40, 168, 255);
    public static final Color GOLD = new Color(235, 185, 78);
    public static final Color GOLD_HOVER = new Color(208, 160, 56);
    public static final Color SUCCESS = new Color(34, 197, 94);
    public static final Color SUCCESS_HOVER = new Color(22, 163, 74);
    public static final Color DANGER = new Color(239, 68, 68);
    public static final Color DANGER_HOVER = new Color(195, 38, 38);
    public static final Color PURPLE = new Color(139, 92, 246);

    public static final Color TEXT_WHITE = new Color(244, 247, 252);
    public static final Color TEXT_MUTED = new Color(152, 168, 194);

    // Compatibility constants
    public static final Color NAVY = SIDEBAR_BG;
    public static final Color NAVY_DARK = BG_DARK;
    public static final Color NAVY_HOVER = CARD_LIGHT;
    public static final Color BLUE = PRIMARY;
    public static final Color BLUE_HOVER = PRIMARY_HOVER;
    public static final Color BG_LIGHT = BG_DARK;
    public static final Color WHITE = Color.WHITE;
    public static final Color BORDER = BORDER_COLOR;
    public static final Color TEXT_DARK = new Color(25, 36, 56);

    // Unified Fonts
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBHEADING = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("EEEE, MMM dd, yyyy  hh:mm a");

    private static BufferedImage cachedOfficeBg;
    private static boolean imageLoadAttempted = false;

    public enum IconType {
        SHIELD, USER, USERS, LOCK, EYE, EYE_OFF,
        HOME, BUILDING, SITEMAP, BRIEFCASE, WALLET, CHART,
        GEAR, LOGOUT, ARROWS, ADD_USER, ADD_BUILDING,
        DOCUMENT, CALENDAR, BELL, SEARCH, BOLT, MENU, PLUS
    }

    public static BufferedImage getOfficeBackground() {
        if (imageLoadAttempted) {
            return cachedOfficeBg;
        }
        imageLoadAttempted = true;

        String[] resourcePaths = {
            "/hrms/office_bg.jpg",
            "/hrms/office_bg.png",
            "/hrms/office_bg.jpeg",
            "/office_bg.jpg",
            "/office_bg.png"
        };

        for (String path : resourcePaths) {
            try (InputStream is = UIStyle.class.getResourceAsStream(path)) {
                if (is != null) {
                    cachedOfficeBg = ImageIO.read(is);
                    if (cachedOfficeBg != null) {
                        return cachedOfficeBg;
                    }
                }
            } catch (Exception ignored) {
            }
        }

        String[] filePaths = {
            "src/hrms/office_bg.jpg",
            "src/hrms/office_bg.png",
            "src/hrms/office_bg.jpeg",
            "office_bg.jpg",
            "office_bg.png"
        };

        for (String path : filePaths) {
            try {
                File f = new File(path);
                if (f.exists() && f.isFile()) {
                    cachedOfficeBg = ImageIO.read(f);
                    if (cachedOfficeBg != null) {
                        return cachedOfficeBg;
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    public static void drawImageCover(Graphics2D g2, BufferedImage img,
                                      int x, int y, int width, int height, double verticalFocus) {
        if (img == null || width <= 0 || height <= 0) {
            return;
        }
        double imgW = img.getWidth();
        double imgH = img.getHeight();
        double scale = Math.max(width / imgW, height / imgH);

        int drawW = (int) Math.ceil(imgW * scale);
        int drawH = (int) Math.ceil(imgH * scale);
        int drawX = x + (width - drawW) / 2;
        int drawY = y + (int) ((height - drawH) * verticalFocus);

        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.drawImage(img, drawX, drawY, drawW, drawH, null);
    }

    public static void maximizeFrame(JFrame frame) {
        frame.setMinimumSize(new Dimension(1024, 680));
        frame.setSize(1280, 760);
        frame.setLocationRelativeTo(null);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    public static String formatCurrency(double amount) {
        return String.format("%,.2f EGP", amount);
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "-";
        }
        return dateTime.format(DATE_FORMATTER);
    }

    public static JLabel createHeading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_HEADING);
        label.setForeground(TEXT_WHITE);
        return label;
    }

    public static JLabel createMutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_BODY);
        label.setForeground(TEXT_MUTED);
        return label;
    }

    public static JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(new Color(214, 226, 245));
        return label;
    }

    public static RoundedButton createPrimaryButton(String text) {
        return new RoundedButton(text, PRIMARY, PRIMARY_HOVER, TEXT_WHITE, new Color(96, 175, 255, 110), 10);
    }

    public static RoundedButton createSuccessButton(String text) {
        return new RoundedButton(text, new Color(22, 163, 74), SUCCESS, TEXT_WHITE, null, 10);
    }

    public static RoundedButton createDangerButton(String text) {
        return new RoundedButton(text, new Color(185, 28, 28), DANGER, TEXT_WHITE, null, 10);
    }

    public static RoundedButton createGoldButton(String text) {
        return new RoundedButton(text, GOLD, GOLD_HOVER, BG_DARK, null, 10);
    }

    public static RoundedButton createSecondaryButton(String text) {
        return new RoundedButton(text, CARD_LIGHT, new Color(36, 62, 108), TEXT_WHITE, BORDER_COLOR, 10);
    }

    public static RoundedButton createStyledButton(String text, Color bg, Color hoverBg, Color fg) {
        return new RoundedButton(text, bg, hoverBg, fg, null, 10);
    }

    public static RoundedButton createNavButton(String text, boolean active) {
        return createNavButton(text, null, active);
    }

    public static RoundedButton createNavButton(String text, IconType iconType, boolean active) {
        Color bg = active ? PRIMARY : SIDEBAR_BG;
        Color hover = active ? PRIMARY_HOVER : CARD_BG;
        Color fg = active ? TEXT_WHITE : new Color(192, 206, 228);
        RoundedButton btn = new RoundedButton(text, bg, hover, fg, null, 10);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setIconTextGap(12);
        if (iconType != null) {
            btn.setIcon(new VectorIcon(iconType, 17, active ? TEXT_WHITE : TEXT_MUTED));
        }
        btn.setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 14));
        btn.setBorder(new EmptyBorder(10, 16, 10, 14));
        btn.setMaximumSize(new Dimension(212, 42));
        btn.setPreferredSize(new Dimension(212, 42));
        return btn;
    }

    public static void setNavActive(JButton button, boolean active) {
        setNavActive(button, null, active);
    }

    public static void setNavActive(JButton button, IconType iconType, boolean active) {
        if (button instanceof RoundedButton) {
            ((RoundedButton) button).setColors(
                    active ? PRIMARY : SIDEBAR_BG,
                    active ? PRIMARY_HOVER : CARD_BG,
                    active ? TEXT_WHITE : new Color(192, 206, 228)
            );
        } else {
            button.setBackground(active ? PRIMARY : SIDEBAR_BG);
            button.setForeground(active ? TEXT_WHITE : new Color(192, 206, 228));
        }
        if (iconType != null) {
            button.setIcon(new VectorIcon(iconType, 17, active ? TEXT_WHITE : TEXT_MUTED));
        }
        button.setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 14));
    }

    public static void styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_WHITE);
        field.setCaretColor(TEXT_WHITE);
        field.setBackground(INPUT_BG);
        field.setOpaque(true);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
    }

    public static Border createCardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(16, 18, 16, 18)
        );
    }

    public static JPanel createWhiteCard() {
        return createDarkCard();
    }

    public static RoundedPanel createDarkCard() {
        RoundedPanel card = new RoundedPanel(16, CARD_BG);
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        return card;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(36);
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_WHITE);
        table.setBackground(CARD_BG);
        table.setGridColor(new Color(34, 52, 88));
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(PRIMARY);
        table.setSelectionForeground(Color.WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(SIDEBAR_BG);
        header.setForeground(TEXT_MUTED);
        header.setPreferredSize(new Dimension(0, 40));
        header.setReorderingAllowed(false);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                if (isSelected) {
                    setBackground(PRIMARY);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(row % 2 == 0 ? CARD_BG : new Color(21, 36, 68));
                    setForeground(TEXT_WHITE);
                    if (value != null) {
                        String text = value.toString();
                        if ("Active".equalsIgnoreCase(text)) {
                            setForeground(SUCCESS);
                        } else if ("Review".equalsIgnoreCase(text) || "On Hold".equalsIgnoreCase(text)) {
                            setForeground(GOLD);
                        } else if ("Completed".equalsIgnoreCase(text)) {
                            setForeground(CYAN_GLOW);
                        }
                    }
                }
                return this;
            }
        });
    }

    // AL-AZHAR Emblem + Brand Title
    public static JPanel createLogoHeader(boolean large) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, large ? 12 : 10, 0));
        panel.setOpaque(false);

        int size = large ? 48 : 36;
        JPanel emblem = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                paintCorpEmblem(g2, 2, 2, size - 4, size - 4);
                g2.dispose();
            }
        };
        emblem.setOpaque(false);
        emblem.setPreferredSize(new Dimension(size, size));

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel title = new JLabel("AL-AZHAR");
        title.setFont(new Font("Segoe UI", Font.BOLD, large ? 24 : 17));
        title.setForeground(GOLD);

        JLabel sub = new JLabel(large ? "Enterprise Management System" : "Al-Azhar Suite");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, large ? 11 : 10));
        sub.setForeground(TEXT_MUTED);

        textPanel.add(title);
        textPanel.add(sub);

        panel.add(emblem);
        panel.add(textPanel);
        return panel;
    }

    public static void paintCorpEmblem(Graphics2D g2, int x, int y, int w, int h) {
        g2.setColor(GOLD);
        g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int cx = x + w / 2;
        int cy = y + h / 2;
        int r = Math.min(w, h) / 2 - 2;

        // Outer rotated diamond
        Path2D diamond = new Path2D.Double();
        diamond.moveTo(cx, cy - r);
        diamond.lineTo(cx + r, cy);
        diamond.lineTo(cx, cy + r);
        diamond.lineTo(cx - r, cy);
        diamond.closePath();
        g2.draw(diamond);

        // Inner overlapping square
        int ir = (int) (r * 0.66);
        g2.drawRect(cx - ir, cy - ir, ir * 2, ir * 2);

        // Center bright dot
        g2.fillOval(cx - 3, cy - 3, 6, 6);
    }

    // Crisp Anti-Aliased Vector Icons
    public static class VectorIcon implements Icon {
        private final IconType type;
        private final int size;
        private final Color color;

        public VectorIcon(IconType type, int size, Color color) {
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
            g2.setColor(color);
            g2.setStroke(new BasicStroke(Math.max(1.5f, size * 0.095f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.translate(x, y);

            double s = size;
            switch (type) {
                case SHIELD: {
                    Path2D p = new Path2D.Double();
                    p.moveTo(s * 0.50, s * 0.10);
                    p.lineTo(s * 0.84, s * 0.24);
                    p.lineTo(s * 0.84, s * 0.52);
                    p.quadTo(s * 0.84, s * 0.80, s * 0.50, s * 0.92);
                    p.quadTo(s * 0.16, s * 0.80, s * 0.16, s * 0.52);
                    p.lineTo(s * 0.16, s * 0.24);
                    p.closePath();
                    g2.draw(p);
                    g2.drawLine((int) (s * 0.50), (int) (s * 0.14), (int) (s * 0.50), (int) (s * 0.88));
                    break;
                }
                case USER: {
                    g2.drawOval((int) (s * 0.30), (int) (s * 0.14), (int) (s * 0.40), (int) (s * 0.40));
                    g2.drawArc((int) (s * 0.16), (int) (s * 0.56), (int) (s * 0.68), (int) (s * 0.46), 0, 180);
                    break;
                }
                case USERS: {
                    g2.drawOval((int) (s * 0.20), (int) (s * 0.18), (int) (s * 0.34), (int) (s * 0.34));
                    g2.drawArc((int) (s * 0.08), (int) (s * 0.56), (int) (s * 0.58), (int) (s * 0.42), 0, 180);
                    g2.drawOval((int) (s * 0.56), (int) (s * 0.24), (int) (s * 0.26), (int) (s * 0.26));
                    g2.drawArc((int) (s * 0.52), (int) (s * 0.56), (int) (s * 0.40), (int) (s * 0.36), 0, 150);
                    break;
                }
                case LOCK: {
                    g2.drawRoundRect((int) (s * 0.20), (int) (s * 0.44), (int) (s * 0.60), (int) (s * 0.44), 4, 4);
                    g2.drawArc((int) (s * 0.30), (int) (s * 0.14), (int) (s * 0.40), (int) (s * 0.52), 0, 180);
                    break;
                }
                case EYE: {
                    Path2D e = new Path2D.Double();
                    e.moveTo(s * 0.10, s * 0.50);
                    e.quadTo(s * 0.50, s * 0.14, s * 0.90, s * 0.50);
                    e.quadTo(s * 0.50, s * 0.86, s * 0.10, s * 0.50);
                    g2.draw(e);
                    g2.fillOval((int) (s * 0.38), (int) (s * 0.38), (int) (s * 0.24), (int) (s * 0.24));
                    break;
                }
                case EYE_OFF: {
                    Path2D e = new Path2D.Double();
                    e.moveTo(s * 0.10, s * 0.50);
                    e.quadTo(s * 0.50, s * 0.16, s * 0.90, s * 0.50);
                    e.quadTo(s * 0.50, s * 0.84, s * 0.10, s * 0.50);
                    g2.draw(e);
                    g2.drawLine((int) (s * 0.18), (int) (s * 0.82), (int) (s * 0.82), (int) (s * 0.18));
                    break;
                }
                case HOME: {
                    Path2D h = new Path2D.Double();
                    h.moveTo(s * 0.14, s * 0.48);
                    h.lineTo(s * 0.50, s * 0.16);
                    h.lineTo(s * 0.86, s * 0.48);
                    g2.draw(h);
                    g2.drawRect((int) (s * 0.24), (int) (s * 0.46), (int) (s * 0.52), (int) (s * 0.40));
                    break;
                }
                case BUILDING: {
                    g2.drawRect((int) (s * 0.18), (int) (s * 0.14), (int) (s * 0.44), (int) (s * 0.72));
                    g2.drawRect((int) (s * 0.62), (int) (s * 0.36), (int) (s * 0.22), (int) (s * 0.50));
                    g2.drawLine((int) (s * 0.30), (int) (s * 0.30), (int) (s * 0.36), (int) (s * 0.30));
                    g2.drawLine((int) (s * 0.44), (int) (s * 0.30), (int) (s * 0.50), (int) (s * 0.30));
                    g2.drawLine((int) (s * 0.30), (int) (s * 0.48), (int) (s * 0.36), (int) (s * 0.48));
                    g2.drawLine((int) (s * 0.44), (int) (s * 0.48), (int) (s * 0.50), (int) (s * 0.48));
                    break;
                }
                case SITEMAP: {
                    g2.drawRect((int) (s * 0.38), (int) (s * 0.14), (int) (s * 0.24), (int) (s * 0.20));
                    g2.drawLine((int) (s * 0.50), (int) (s * 0.34), (int) (s * 0.50), (int) (s * 0.52));
                    g2.drawLine((int) (s * 0.20), (int) (s * 0.52), (int) (s * 0.80), (int) (s * 0.52));
                    g2.drawLine((int) (s * 0.20), (int) (s * 0.52), (int) (s * 0.20), (int) (s * 0.66));
                    g2.drawLine((int) (s * 0.80), (int) (s * 0.52), (int) (s * 0.80), (int) (s * 0.66));
                    g2.drawRect((int) (s * 0.10), (int) (s * 0.66), (int) (s * 0.20), (int) (s * 0.18));
                    g2.drawRect((int) (s * 0.70), (int) (s * 0.66), (int) (s * 0.20), (int) (s * 0.18));
                    break;
                }
                case BRIEFCASE: {
                    g2.drawRoundRect((int) (s * 0.14), (int) (s * 0.28), (int) (s * 0.72), (int) (s * 0.56), 4, 4);
                    g2.drawArc((int) (s * 0.36), (int) (s * 0.12), (int) (s * 0.28), (int) (s * 0.30), 0, 180);
                    g2.drawLine((int) (s * 0.14), (int) (s * 0.52), (int) (s * 0.86), (int) (s * 0.52));
                    break;
                }
                case WALLET: {
                    g2.drawRoundRect((int) (s * 0.12), (int) (s * 0.22), (int) (s * 0.76), (int) (s * 0.56), 4, 4);
                    g2.drawLine((int) (s * 0.12), (int) (s * 0.40), (int) (s * 0.88), (int) (s * 0.40));
                    g2.fillOval((int) (s * 0.64), (int) (s * 0.52), (int) (s * 0.12), (int) (s * 0.12));
                    break;
                }
                case CHART: {
                    g2.drawLine((int) (s * 0.16), (int) (s * 0.84), (int) (s * 0.86), (int) (s * 0.84));
                    g2.drawLine((int) (s * 0.26), (int) (s * 0.84), (int) (s * 0.26), (int) (s * 0.52));
                    g2.drawLine((int) (s * 0.50), (int) (s * 0.84), (int) (s * 0.50), (int) (s * 0.22));
                    g2.drawLine((int) (s * 0.74), (int) (s * 0.84), (int) (s * 0.74), (int) (s * 0.38));
                    break;
                }
                case GEAR: {
                    g2.drawOval((int) (s * 0.32), (int) (s * 0.32), (int) (s * 0.36), (int) (s * 0.36));
                    g2.drawOval((int) (s * 0.18), (int) (s * 0.18), (int) (s * 0.64), (int) (s * 0.64));
                    break;
                }
                case LOGOUT: {
                    g2.drawLine((int) (s * 0.18), (int) (s * 0.18), (int) (s * 0.18), (int) (s * 0.82));
                    g2.drawLine((int) (s * 0.18), (int) (s * 0.18), (int) (s * 0.48), (int) (s * 0.18));
                    g2.drawLine((int) (s * 0.18), (int) (s * 0.82), (int) (s * 0.48), (int) (s * 0.82));
                    g2.drawLine((int) (s * 0.40), (int) (s * 0.50), (int) (s * 0.84), (int) (s * 0.50));
                    g2.drawLine((int) (s * 0.68), (int) (s * 0.34), (int) (s * 0.84), (int) (s * 0.50));
                    g2.drawLine((int) (s * 0.68), (int) (s * 0.66), (int) (s * 0.84), (int) (s * 0.50));
                    break;
                }
                case ARROWS: {
                    g2.drawLine((int) (s * 0.18), (int) (s * 0.34), (int) (s * 0.82), (int) (s * 0.34));
                    g2.drawLine((int) (s * 0.66), (int) (s * 0.20), (int) (s * 0.82), (int) (s * 0.34));
                    g2.drawLine((int) (s * 0.66), (int) (s * 0.48), (int) (s * 0.82), (int) (s * 0.34));
                    g2.drawLine((int) (s * 0.82), (int) (s * 0.66), (int) (s * 0.18), (int) (s * 0.66));
                    g2.drawLine((int) (s * 0.34), (int) (s * 0.52), (int) (s * 0.18), (int) (s * 0.66));
                    g2.drawLine((int) (s * 0.34), (int) (s * 0.80), (int) (s * 0.18), (int) (s * 0.66));
                    break;
                }
                case ADD_USER: {
                    g2.drawOval((int) (s * 0.22), (int) (s * 0.16), (int) (s * 0.34), (int) (s * 0.34));
                    g2.drawArc((int) (s * 0.10), (int) (s * 0.56), (int) (s * 0.58), (int) (s * 0.40), 0, 180);
                    g2.drawLine((int) (s * 0.76), (int) (s * 0.30), (int) (s * 0.76), (int) (s * 0.58));
                    g2.drawLine((int) (s * 0.62), (int) (s * 0.44), (int) (s * 0.90), (int) (s * 0.44));
                    break;
                }
                case ADD_BUILDING:
                case PLUS: {
                    g2.drawLine((int) (s * 0.50), (int) (s * 0.18), (int) (s * 0.50), (int) (s * 0.82));
                    g2.drawLine((int) (s * 0.18), (int) (s * 0.50), (int) (s * 0.82), (int) (s * 0.50));
                    break;
                }
                case DOCUMENT: {
                    g2.drawRoundRect((int) (s * 0.20), (int) (s * 0.12), (int) (s * 0.60), (int) (s * 0.76), 4, 4);
                    g2.drawLine((int) (s * 0.32), (int) (s * 0.34), (int) (s * 0.68), (int) (s * 0.34));
                    g2.drawLine((int) (s * 0.32), (int) (s * 0.52), (int) (s * 0.68), (int) (s * 0.52));
                    g2.drawLine((int) (s * 0.32), (int) (s * 0.70), (int) (s * 0.56), (int) (s * 0.70));
                    break;
                }
                case CALENDAR: {
                    g2.drawRoundRect((int) (s * 0.14), (int) (s * 0.22), (int) (s * 0.72), (int) (s * 0.64), 4, 4);
                    g2.drawLine((int) (s * 0.14), (int) (s * 0.42), (int) (s * 0.86), (int) (s * 0.42));
                    g2.drawLine((int) (s * 0.32), (int) (s * 0.12), (int) (s * 0.32), (int) (s * 0.28));
                    g2.drawLine((int) (s * 0.68), (int) (s * 0.12), (int) (s * 0.68), (int) (s * 0.28));
                    break;
                }
                case BELL: {
                    g2.drawArc((int) (s * 0.24), (int) (s * 0.16), (int) (s * 0.52), (int) (s * 0.56), 0, 180);
                    g2.drawLine((int) (s * 0.24), (int) (s * 0.44), (int) (s * 0.18), (int) (s * 0.72));
                    g2.drawLine((int) (s * 0.76), (int) (s * 0.44), (int) (s * 0.82), (int) (s * 0.72));
                    g2.drawLine((int) (s * 0.16), (int) (s * 0.72), (int) (s * 0.84), (int) (s * 0.72));
                    break;
                }
                case SEARCH: {
                    g2.drawOval((int) (s * 0.16), (int) (s * 0.16), (int) (s * 0.50), (int) (s * 0.50));
                    g2.drawLine((int) (s * 0.58), (int) (s * 0.58), (int) (s * 0.84), (int) (s * 0.84));
                    break;
                }
                case BOLT: {
                    Path2D b = new Path2D.Double();
                    b.moveTo(s * 0.56, s * 0.12);
                    b.lineTo(s * 0.24, s * 0.54);
                    b.lineTo(s * 0.50, s * 0.54);
                    b.lineTo(s * 0.44, s * 0.88);
                    b.lineTo(s * 0.76, s * 0.46);
                    b.lineTo(s * 0.50, s * 0.46);
                    b.closePath();
                    g2.draw(b);
                    break;
                }
                case MENU: {
                    g2.drawLine((int) (s * 0.16), (int) (s * 0.28), (int) (s * 0.84), (int) (s * 0.28));
                    g2.drawLine((int) (s * 0.16), (int) (s * 0.50), (int) (s * 0.84), (int) (s * 0.50));
                    g2.drawLine((int) (s * 0.16), (int) (s * 0.72), (int) (s * 0.84), (int) (s * 0.72));
                    break;
                }
            }
            g2.dispose();
        }
    }

    public static JPanel createIconBadge(IconType type, int boxSize, int iconSize, Color bgColor, Color iconColor, boolean circular) {
        JPanel badge = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bgColor);
                if (circular) {
                    g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                    g2.setColor(new Color(iconColor.getRed(), iconColor.getGreen(), iconColor.getBlue(), 145));
                    g2.setStroke(new BasicStroke(1.3f));
                    g2.drawOval(1, 1, getWidth() - 3, getHeight() - 3);
                } else {
                    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                }
                g2.dispose();
            }
        };
        badge.setOpaque(false);
        badge.setPreferredSize(new Dimension(boxSize, boxSize));
        badge.setMinimumSize(new Dimension(boxSize, boxSize));
        badge.setMaximumSize(new Dimension(boxSize, boxSize));
        badge.add(new JLabel(new VectorIcon(type, iconSize, iconColor)));
        return badge;
    }

    public static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color startColor;
        private final Color endColor;
        private final Color borderColor;

        public RoundedPanel(int radius, Color bgColor) {
            this(radius, bgColor, bgColor, BORDER_COLOR);
        }

        public RoundedPanel(int radius, Color startColor, Color endColor, Color borderColor) {
            this.radius = radius;
            this.startColor = startColor;
            this.endColor = endColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Paint paint = startColor.equals(endColor)
                    ? startColor
                    : new GradientPaint(0, 0, startColor, getWidth(), getHeight(), endColor);

            g2.setPaint(paint);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);

            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1.1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class RoundedButton extends JButton {
        private Color bgColor;
        private Color hoverColor;
        private final Color borderColor;
        private final int radius;
        private boolean hovered = false;

        public RoundedButton(String text, Color bgColor, Color hoverColor,
                             Color fgColor, Color borderColor, int radius) {
            super(text);
            this.bgColor = bgColor;
            this.hoverColor = hoverColor;
            this.borderColor = borderColor;
            this.radius = radius;

            setForeground(fgColor);
            setFont(FONT_BOLD);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 16, 9, 16));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public void setColors(Color bgColor, Color hoverColor, Color fgColor) {
            this.bgColor = bgColor;
            this.hoverColor = hoverColor;
            setForeground(fgColor);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color c1 = hovered ? hoverColor : bgColor;
            Color c2 = hovered ? bgColor : c1.darker();
            g2.setPaint(new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);

            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class PortalButton extends JButton {
        private final IconType iconType;
        private final String mainText;
        private final String subText;
        private final boolean primary;
        private boolean hovered = false;

        public PortalButton(IconType iconType, String mainText, String subText, boolean primary) {
            this.iconType = iconType;
            this.mainText = mainText;
            this.subText = subText;
            this.primary = primary;

            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(380, 74));
            setMaximumSize(new Dimension(380, 74));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            if (primary) {
                Color c1 = hovered ? new Color(50, 145, 255) : new Color(30, 128, 255);
                Color c2 = hovered ? new Color(26, 108, 240) : new Color(18, 92, 224);
                g2.setPaint(new GradientPaint(0, 0, c1, w, h, c2));
                g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
                g2.setColor(new Color(120, 195, 255, 130));
            } else {
                Color c1 = hovered ? new Color(30, 52, 92, 235) : new Color(18, 34, 66, 225);
                Color c2 = hovered ? new Color(22, 40, 74, 235) : new Color(13, 25, 50, 225);
                g2.setPaint(new GradientPaint(0, 0, c1, w, h, c2));
                g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
                g2.setColor(new Color(72, 106, 162, 165));
            }
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);

            if (primary) {
                g2.setColor(new Color(255, 255, 255, 36));
                g2.fillOval(18, (h - 38) / 2, 38, 38);
            }
            new VectorIcon(iconType, 22, TEXT_WHITE).paintIcon(this, g2, 26, (h - 22) / 2);

            g2.setColor(TEXT_WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2.drawString(mainText, 72, h / 2 - 2);

            g2.setColor(primary ? new Color(214, 232, 255) : TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            g2.drawString(subText, 72, h / 2 + 18);

            g2.setColor(TEXT_WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
            g2.drawString("→", w - 38, h / 2 + 7);

            g2.dispose();
        }
    }

    public static class ActionTileButton extends JButton {
        private final IconType iconType;
        private final String label;
        private final Color iconColor;
        private final boolean circularBadge;
        private boolean hovered = false;

        public ActionTileButton(IconType iconType, String label, Color iconColor, boolean circularBadge) {
            this.iconType = iconType;
            this.label = label;
            this.iconColor = iconColor;
            this.circularBadge = circularBadge;

            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            Color bg1 = hovered ? new Color(30, 52, 92) : new Color(20, 36, 68);
            Color bg2 = hovered ? new Color(22, 40, 74) : new Color(15, 28, 54);
            g2.setPaint(new GradientPaint(0, 0, bg1, w, h, bg2));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);

            g2.setColor(hovered ? new Color(84, 134, 214) : new Color(46, 72, 118, 175));
            g2.setStroke(new BasicStroke(1.1f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);

            int badgeSize = 34;
            int bx = (w - badgeSize) / 2;
            int by = Math.max(10, h / 2 - badgeSize + 6);

            g2.setColor(new Color(iconColor.getRed(), iconColor.getGreen(), iconColor.getBlue(), 40));
            if (circularBadge) {
                g2.fillOval(bx, by, badgeSize, badgeSize);
            } else {
                g2.fillRoundRect(bx, by, badgeSize, badgeSize, 10, 10);
            }

            new VectorIcon(iconType, 18, iconColor).paintIcon(this, g2, bx + 8, by + 8);

            g2.setColor(TEXT_WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(label, (w - fm.stringWidth(label)) / 2, by + badgeSize + 20);

            g2.dispose();
        }
    }

    public static class IconTextField extends RoundedPanel {
        private final JTextField field;

        public IconTextField(IconType iconType, String placeholder) {
            super(12, new Color(26, 44, 78, 225), new Color(22, 38, 68, 225), new Color(72, 102, 152));
            setLayout(new BorderLayout(10, 0));
            setBorder(new EmptyBorder(4, 14, 4, 14));
            setMaximumSize(new Dimension(360, 46));
            setPreferredSize(new Dimension(360, 46));

            add(new JLabel(new VectorIcon(iconType, 18, TEXT_MUTED)), BorderLayout.WEST);

            field = new JTextField() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    if (getText().isEmpty()) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setColor(TEXT_MUTED);
                        g2.setFont(FONT_BODY);
                        FontMetrics fm = g2.getFontMetrics();
                        g2.drawString(placeholder, 2, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                        g2.dispose();
                    }
                }
            };
            field.setOpaque(false);
            field.setBorder(BorderFactory.createEmptyBorder());
            field.setForeground(TEXT_WHITE);
            field.setCaretColor(TEXT_WHITE);
            field.setFont(FONT_BODY);
            add(field, BorderLayout.CENTER);
        }

        public String getText() {
            return field.getText();
        }

        public void setText(String text) {
            field.setText(text);
        }
    }

    public static class IconPasswordField extends RoundedPanel {
        private final JPasswordField field;
        private boolean visible = false;

        public IconPasswordField(String placeholder) {
            super(12, new Color(26, 44, 78, 225), new Color(22, 38, 68, 225), new Color(72, 102, 152));
            setLayout(new BorderLayout(10, 0));
            setBorder(new EmptyBorder(4, 14, 4, 10));
            setMaximumSize(new Dimension(360, 46));
            setPreferredSize(new Dimension(360, 46));

            add(new JLabel(new VectorIcon(IconType.LOCK, 18, TEXT_MUTED)), BorderLayout.WEST);

            field = new JPasswordField() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    if (getPassword().length == 0) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setColor(TEXT_MUTED);
                        g2.setFont(FONT_BODY);
                        FontMetrics fm = g2.getFontMetrics();
                        g2.drawString(placeholder, 2, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                        g2.dispose();
                    }
                }
            };
            field.setOpaque(false);
            field.setBorder(BorderFactory.createEmptyBorder());
            field.setForeground(TEXT_WHITE);
            field.setCaretColor(TEXT_WHITE);
            field.setFont(FONT_BODY);
            field.setEchoChar('•');
            add(field, BorderLayout.CENTER);

            JButton eyeBtn = new JButton(new VectorIcon(IconType.EYE, 18, TEXT_MUTED));
            eyeBtn.setContentAreaFilled(false);
            eyeBtn.setBorderPainted(false);
            eyeBtn.setFocusPainted(false);
            eyeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            eyeBtn.setPreferredSize(new Dimension(32, 32));
            eyeBtn.addActionListener(e -> {
                visible = !visible;
                field.setEchoChar(visible ? (char) 0 : '•');
                eyeBtn.setIcon(new VectorIcon(visible ? IconType.EYE_OFF : IconType.EYE, 18, visible ? TEXT_WHITE : TEXT_MUTED));
            });
            add(eyeBtn, BorderLayout.EAST);
        }

        public char[] getPassword() {
            return field.getPassword();
        }

        public void setText(String text) {
            field.setText(text);
        }
    }

    // Full-screen Enterprise Login Background: Night Skyscrapers + Glowing Royal-Blue S-Curve + Deep Navy
    public static class AuthBackgroundPanel extends JPanel {
        public AuthBackgroundPanel(JComponent rightContent) {
            setLayout(new GridLayout(1, 2));
            setOpaque(true);
            setBackground(BG_DARK);

            JPanel leftBrand = new JPanel(new BorderLayout());
            leftBrand.setOpaque(false);
            leftBrand.setBorder(new EmptyBorder(36, 44, 36, 40));
            leftBrand.add(createLogoHeader(true), BorderLayout.NORTH);

            JPanel rightHolder = new JPanel(new GridBagLayout());
            rightHolder.setOpaque(false);
            rightHolder.setBorder(new EmptyBorder(24, 24, 24, 36));
            rightHolder.add(rightContent);

            add(leftBrand);
            add(rightHolder);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int photoW = (int) (w * 0.64);

            BufferedImage bgImg = getOfficeBackground();
            if (bgImg != null) {
                drawImageCover(g2, bgImg, 0, 0, photoW, h, 0.52);
                GradientPaint topShade = new GradientPaint(
                        0, 0, new Color(6, 16, 38, 195),
                        0, (int) (h * 0.40), new Color(6, 16, 38, 25)
                );
                g2.setPaint(topShade);
                g2.fillRect(0, 0, photoW, h);
            } else {
                g2.setPaint(new GradientPaint(0, 0, new Color(8, 17, 36), photoW, h, new Color(18, 52, 108)));
                g2.fillRect(0, 0, photoW, h);
            }

            // Glowing Royal-Blue Sweeping S-Curve Ribbon
            Path2D waveGlow = new Path2D.Double();
            waveGlow.moveTo(w * 0.60, 0);
            waveGlow.curveTo(w * 0.42, h * 0.25, w * 0.57, h * 0.65, w * 0.40, h);
            waveGlow.lineTo(w, h);
            waveGlow.lineTo(w, 0);
            waveGlow.closePath();

            g2.setPaint(new GradientPaint(
                    (float) (w * 0.40), 0, new Color(28, 134, 255),
                    (float) (w * 0.60), h, new Color(10, 68, 185)
            ));
            g2.fill(waveGlow);

            // Deep Navy Right Overlay
            Path2D darkRight = new Path2D.Double();
            darkRight.moveTo(w * 0.635, 0);
            darkRight.curveTo(w * 0.455, h * 0.25, w * 0.595, h * 0.66, w * 0.435, h);
            darkRight.lineTo(w, h);
            darkRight.lineTo(w, 0);
            darkRight.closePath();

            g2.setPaint(new GradientPaint(
                    (float) (w * 0.44), 0, new Color(8, 18, 40),
                    w, h, new Color(4, 10, 24)
            ));
            g2.fill(darkRight);

            Path2D accentStroke = new Path2D.Double();
            accentStroke.moveTo(w * 0.635, 0);
            accentStroke.curveTo(w * 0.455, h * 0.25, w * 0.595, h * 0.66, w * 0.435, h);
            g2.setColor(new Color(98, 186, 255, 115));
            g2.setStroke(new BasicStroke(2.0f));
            g2.draw(accentStroke);

            g2.dispose();
        }
    }

    // Panoramic Night Skyline Banner for Dashboard Headers
    public static class SkylineBannerPanel extends JPanel {
        public SkylineBannerPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            Shape clip = new java.awt.geom.RoundRectangle2D.Double(0, 0, w - 1, h - 1, 16, 16);
            g2.setClip(clip);

            BufferedImage bgImg = getOfficeBackground();
            if (bgImg != null) {
                drawImageCover(g2, bgImg, 0, 0, w, h, 0.35);
                g2.setPaint(new GradientPaint(
                        0, 0, new Color(9, 22, 48, 220),
                        w, 0, new Color(14, 38, 82, 130)
                ));
                g2.fillRect(0, 0, w, h);
            } else {
                g2.setPaint(new GradientPaint(0, 0, new Color(14, 30, 62), w, h, new Color(22, 52, 102)));
                g2.fillRect(0, 0, w, h);
            }

            g2.setClip(null);
            g2.setColor(new Color(56, 112, 198, 130));
            g2.setStroke(new BasicStroke(1.1f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);

            g2.dispose();
            super.paintComponent(g);
        }
    }
}
