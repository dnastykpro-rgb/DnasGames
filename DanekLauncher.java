import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class DanekLauncher extends JFrame {

    private final Map<String, JPanel> gameCards = new HashMap<>();
    private final Set<String> installedGames = new HashSet<>();
    private GameData currentGame;
    private Point dragOffset;

    private JPanel mainContainer, heroArtPanel;
    private JLabel lblBadge, lblTitle, lblSub, lblDesc;
    private JButton btnAction;
    private JProgressBar downloadBar;

    static class GameData {
        String id, title, sub, desc, size, shortTag;
        Color c1, c2, accent;

        GameData(String id, String shortTag, String title, String sub, String desc, String size, Color c1, Color c2, Color accent) {
            this.id = id;
            this.shortTag = shortTag;
            this.title = title;
            this.sub = sub;
            this.desc = desc;
            this.size = size;
            this.c1 = c1;
            this.c2 = c2;
            this.accent = accent;
        }
    }

    private final GameData[] games = {
        new GameData("gtav", "GTA V", "Grand Theft Auto V", "Enhanced Edition • Лос-Сантос",
            "Солнечный мегаполис, дерзкие ограбления и криминальный мир трех героев в культовом экшене.", "112.4 ГБ",
            new Color(16, 65, 42), new Color(11, 22, 18), new Color(76, 175, 80)),
        new GameData("gtavi", "GTA VI", "Grand Theft Auto VI", "Vice City & Leonida • Эксклюзив Danek Games",
            "Возвращение в неоновый Вайс-Сити. Новый уровень графики и самый масштабный открытый мир.", "185.0 ГБ",
            new Color(115, 22, 78), new Color(25, 10, 38), new Color(255, 64, 129)),
        new GameData("rdr2", "RDR 2", "Red Dead Redemption 2", "Дикий Запад, 1899 год • Сюжет",
            "Атмосферная история Артура Моргана и банды Ван дер Линде на закате эпохи стрелков.", "119.2 ГБ",
            new Color(120, 24, 24), new Color(22, 10, 10), new Color(244, 67, 54))
    };

    public DanekLauncher() {
        setUndecorated(true);
        setSize(1060, 640);
        setLocationRelativeTo(null);
        setShape(new RoundRectangle2D.Double(0, 0, 1060, 640, 28, 28));
        setBackground(new Color(0, 0, 0, 0));

        mainContainer = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(15, 16, 21));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 28, 28);
                g2.dispose();
            }
        };
        mainContainer.setOpaque(false);
        setContentPane(mainContainer);

        mainContainer.add(buildTopBar(), BorderLayout.NORTH);
        mainContainer.add(buildLauncherBody(), BorderLayout.CENTER);

        selectGame(games[0]);
    }

    private JPanel buildTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setPreferredSize(new Dimension(1060, 76));
        top.setBorder(new EmptyBorder(12, 24, 8, 24));

        // Перетаскивание закругленного окна мышью
        top.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) { dragOffset = e.getPoint(); }
        });
        top.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragOffset != null) {
                    Point curr = e.getLocationOnScreen();
                    setLocation(curr.x - dragOffset.x, curr.y - dragOffset.y);
                }
            }
        });

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 4));
        left.setOpaque(false);

        JPanel logo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 165, 0));
                g2.fillRoundRect(0, 0, 46, 46, 14, 14);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, 44, 44, 14, 14);
                g2.setColor(new Color(15, 15, 18));
                g2.setFont(new Font("Arial Black", Font.BOLD, 28));
                g2.drawString("D", 9, 34);
                g2.setFont(new Font("SansSerif", Font.BOLD, 13));
                g2.drawString("★", 30, 40);
                g2.dispose();
            }
        };
        logo.setPreferredSize(new Dimension(48, 48));
        logo.setOpaque(false);
        left.add(logo);

        JLabel title = new JLabel("DANEK GAMES");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        left.add(title);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 6));
        right.setOpaque(false);

        JLabel user = new JLabel("★ Danek_Official  ");
        user.setFont(new Font("Segoe UI", Font.BOLD, 13));
        user.setForeground(new Color(255, 175, 0));
        right.add(user);

        JButton btnClose = createRoundButton("✕", new Color(38, 40, 48), Color.WHITE, 14);
        btnClose.setPreferredSize(new Dimension(40, 36));
        btnClose.addActionListener(e -> System.exit(0));
        right.add(btnClose);

        top.add(left, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);
        return top;
    }

    private JButton createRoundButton(String text, Color bg, Color fg, int radius) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                super.paintComponent(g2);
                g2.dispose();
            }
        };
        b.setBackground(bg);
        b.setForeground(fg);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
    private JPanel buildLauncherBody() {
        JPanel body = new JPanel(new BorderLayout(18, 0));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(10, 24, 24, 24));

        // Левая панель библиотеки
        JPanel sidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(22, 24, 31));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                g2.dispose();
            }
        };
        sidebar.setOpaque(false);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(280, 520));
        sidebar.setBorder(new EmptyBorder(18, 14, 18, 14));

        JLabel libLbl = new JLabel("БИБЛИОТЕКА ИГР");
        libLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        libLbl.setForeground(new Color(130, 135, 150));
        sidebar.add(libLbl);
        sidebar.add(Box.createVerticalStrut(14));

        for (GameData g : games) {
            JPanel card = new JPanel(new BorderLayout(12, 0)) {
                @Override
                protected void paintComponent(Graphics gr) {
                    Graphics2D g2 = (Graphics2D) gr.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(getBackground());
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                    g2.dispose();
                }
            };
            card.setOpaque(false);
            card.setBackground(new Color(30, 33, 42));
            card.setMaximumSize(new Dimension(252, 64));
            card.setBorder(new EmptyBorder(10, 12, 10, 12));
            card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            // Мини-обложка игры
            JPanel miniArt = new JPanel() {
                @Override
                protected void paintComponent(Graphics gr) {
                    Graphics2D g2 = (Graphics2D) gr.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setPaint(new GradientPaint(0, 0, g.c1, 40, 40, g.accent));
                    g2.fillRoundRect(0, 0, 42, 42, 12, 12);
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("Arial Black", Font.BOLD, 11));
                    g2.drawString(g.shortTag, 5, 25);
                    g2.dispose();
                }
            };
            miniArt.setPreferredSize(new Dimension(42, 42));
            miniArt.setOpaque(false);

            JPanel txtWrap = new JPanel(new GridLayout(2, 1));
            txtWrap.setOpaque(false);
            JLabel t = new JLabel(g.title);
            t.setFont(new Font("Segoe UI", Font.BOLD, 13));
            t.setForeground(Color.WHITE);
            JLabel s = new JLabel(g.size);
            s.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            s.setForeground(new Color(150, 155, 170));
            txtWrap.add(t);
            txtWrap.add(s);

            card.add(miniArt, BorderLayout.WEST);
            card.add(txtWrap, BorderLayout.CENTER);
            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) { selectGame(g); }
            });

            gameCards.put(g.id, card);
            sidebar.add(card);
            sidebar.add(Box.createVerticalStrut(10));
        }

        // Правая закругленная панель с красивым стилизованным артом игры
        heroArtPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics gr) {
                Graphics2D g2 = (Graphics2D) gr.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                RoundRectangle2D clip = new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 24, 24);
                g2.setClip(clip);

                // Красивый художественный фон-постер для каждой игры
                GradientPaint gp = new GradientPaint(0, 0, currentGame.c1, getWidth(), getHeight(), currentGame.c2);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Декоративные световые круги и силуэт постера справа
                g2.setColor(new Color(currentGame.accent.getRed(), currentGame.accent.getGreen(), currentGame.accent.getBlue(), 65));
                g2.fillOval(getWidth() - 340, -60, 420, 420);
                g2.setColor(new Color(255, 255, 255, 18));
                g2.setFont(new Font("Arial Black", Font.BOLD, 130));
                g2.drawString(currentGame.shortTag, getWidth() - 430, 290);

                // Плавная виньетка под текст слева
                GradientPaint fade = new GradientPaint(0, 0, new Color(12, 13, 18, 225), getWidth() * 0.75f, 0, new Color(12, 13, 18, 30));
                g2.setPaint(fade);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        heroArtPanel.setOpaque(false);
        heroArtPanel.setBorder(new EmptyBorder(36, 40, 36, 40));

        JPanel infoStack = new JPanel();
        infoStack.setLayout(new BoxLayout(infoStack, BoxLayout.Y_AXIS));
        infoStack.setOpaque(false);

        lblBadge = new JLabel();
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));

        lblTitle = new JLabel();
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblTitle.setForeground(Color.WHITE);

        lblSub = new JLabel();
        lblSub.setFont(new Font("Segoe UI", Font.BOLD, 14));

        lblDesc = new JLabel();
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblDesc.setForeground(new Color(215, 220, 230));

        infoStack.add(lblBadge);
        infoStack.add(Box.createVerticalStrut(10));
        infoStack.add(lblTitle);
        infoStack.add(Box.createVerticalStrut(6));
        infoStack.add(lblSub);
        infoStack.add(Box.createVerticalStrut(18));
        infoStack.add(lblDesc);

        JPanel bottomAction = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        bottomAction.setOpaque(false);

        btnAction = createRoundButton("СКАЧАТЬ", new Color(255, 165, 0), Color.BLACK, 18);
        btnAction.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnAction.setPreferredSize(new Dimension(230, 54));
        btnAction.addActionListener(e -> onActionClick());

        downloadBar = new JProgressBar(0, 100);
        downloadBar.setPreferredSize(new Dimension(260, 14));
        downloadBar.setVisible(false);
        downloadBar.setForeground(new Color(255, 165, 0));
        downloadBar.setBackground(new Color(30, 32, 40));

        bottomAction.add(btnAction);
        bottomAction.add(downloadBar);

        heroArtPanel.add(infoStack, BorderLayout.NORTH);
        heroArtPanel.add(bottomAction, BorderLayout.SOUTH);

        body.add(sidebar, BorderLayout.WEST);
        body.add(heroArtPanel, BorderLayout.CENTER);
        return body;
    }

    private void selectGame(GameData g) {
        currentGame = g;
        for (Map.Entry<String, JPanel> e : gameCards.entrySet()) {
            e.getValue().setBackground(e.getKey().equals(g.id) ? new Color(46, 50, 64) : new Color(30, 33, 42));
            e.getValue().repaint();
        }
        lblBadge.setForeground(g.accent);
        lblSub.setForeground(g.accent);
        lblTitle.setText(g.title);
        lblSub.setText(g.sub);
        lblDesc.setText("<html><body style='width:460px'>" + g.desc + "</body></html>");

        if (installedGames.contains(g.id)) {
            lblBadge.setText("● УСТАНОВЛЕНО  •  " + g.size);
            btnAction.setText("ИГРАТЬ");
            btnAction.setBackground(new Color(76, 175, 80));
            btnAction.setForeground(Color.WHITE);
        } else {
            lblBadge.setText("● ДОСТУПНО К ЗАГРУЗКЕ  •  " + g.size);
            btnAction.setText("СКАЧАТЬ");
            btnAction.setBackground(new Color(255, 165, 0));
            btnAction.setForeground(Color.BLACK);
        }
        heroArtPanel.repaint();
    }
    private void onActionClick() {
        if (!installedGames.contains(currentGame.id)) {
            btnAction.setEnabled(false);
            downloadBar.setVisible(true);
            new Thread(() -> {
                for (int i = 0; i <= 100; i += 4) {
                    int p = i;
                    SwingUtilities.invokeLater(() -> {
                        downloadBar.setValue(p);
                        btnAction.setText("ЗАГРУЗКА " + p + "%");
                    });
                    try { Thread.sleep(50); } catch (InterruptedException ignored) {}
                }
                installedGames.add(currentGame.id);
                SwingUtilities.invokeLater(() -> {
                    downloadBar.setVisible(false);
                    btnAction.setEnabled(true);
                    selectGame(currentGame);
                });
            }).start();
        } else {
            launchFullscreenPrank(currentGame);
        }
    }

    // Полноэкранный режим: заставка игры -> фейковое меню -> ошибка -> перезагрузка -> рабочий стол Windows -> раскрытие пранка
    private void launchFullscreenPrank(GameData game) {
        setVisible(false);
        JWindow fsWin = new JWindow();
        Dimension scr = Toolkit.getDefaultToolkit().getScreenSize();
        fsWin.setBounds(0, 0, scr.width, scr.height);

        CardLayout cards = new CardLayout();
        JPanel stage = new JPanel(cards);
        fsWin.setContentPane(stage);

        // 1. Экран заставки игры на весь экран
        JPanel splash = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, game.c1, getWidth(), getHeight(), Color.BLACK));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial Black", Font.BOLD, 64));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(game.title.toUpperCase(), (getWidth() - fm.stringWidth(game.title.toUpperCase())) / 2, getHeight() / 2);
                g2.setColor(game.accent);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
                g2.drawString("DANEK GAMES PRESENTS • ЗАГРУЗКА МИРА...", (getWidth() / 2) - 210, (getHeight() / 2) + 55);
            }
        };

        // 2. Фейковое главное меню самой игры на весь экран
        JPanel inGameMenu = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, game.c2, getWidth(), getHeight(), game.c1));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        JPanel menuBox = new JPanel();
        menuBox.setLayout(new BoxLayout(menuBox, BoxLayout.Y_AXIS));
        menuBox.setOpaque(false);

        JLabel gLogo = new JLabel(game.title);
        gLogo.setFont(new Font("Arial Black", Font.BOLD, 54));
        gLogo.setForeground(Color.WHITE);
        gLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnStartStory = createRoundButton("▶  ИГРАТЬ (СЮЖЕТНЫЙ РЕЖИМ)", game.accent, Color.WHITE, 20);
        btnStartStory.setFont(new Font("Segoe UI", Font.BOLD, 22));
        btnStartStory.setMaximumSize(new Dimension(420, 68));
        btnStartStory.setAlignmentX(Component.CENTER_ALIGNMENT);

        menuBox.add(gLogo);
        menuBox.add(Box.createVerticalStrut(40));
        menuBox.add(btnStartStory);
        inGameMenu.add(menuBox);

        // 3. Экран фейковой перезагрузки Windows
        JPanel rebootScreen = new JPanel(new GridBagLayout());
        rebootScreen.setBackground(new Color(0, 103, 192));
        JLabel rebootLbl = new JLabel("<html><center><span style='font-size:36px;'>◌</span><br><br>Перезагрузка Windows...</center></html>");
        rebootLbl.setFont(new Font("Segoe UI", Font.PLAIN, 26));
        rebootLbl.setForeground(Color.WHITE);
        rebootScreen.add(rebootLbl);

        // 4. Фейковый рабочий стол с обоями Windows и ярлыком лаунчера
        JPanel fakeDesktop = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                // Классические синие обои Windows Bloom
                g2.setPaint(new GradientPaint(0, 0, new Color(14, 72, 158), getWidth(), getHeight(), new Color(4, 24, 62)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(56, 152, 255, 90));
                g2.fillOval(getWidth() / 3, getHeight() / 4, 520, 380);
            }
        };

        JPanel iconsArea = new JPanel(new FlowLayout(FlowLayout.LEFT, 28, 28));
        iconsArea.setOpaque(false);
        JButton shortcut = new JButton("<html><center><div style='background:#ffa000;color:#000;padding:8px 12px;font-weight:bold;font-size:18px;'>D★</div><br><span style='color:white;font-size:12px;'>Danek Games</span></center></html>");
        shortcut.setContentAreaFilled(false);
        shortcut.setBorderPainted(false);
        shortcut.setFocusPainted(false);
        shortcut.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        iconsArea.add(shortcut);

        // Панель задач Windows снизу
        JPanel taskbar = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 8));
        taskbar.setBackground(new Color(20, 28, 42));
        taskbar.setPreferredSize(new Dimension(scr.width, 46));
        JLabel winStart = new JLabel("⊞  Пуск    |    Поиск    |    Проводник");
        winStart.setForeground(Color.WHITE);
        winStart.setFont(new Font("Segoe UI", Font.BOLD, 13));
        taskbar.add(winStart);

        fakeDesktop.add(iconsArea, BorderLayout.CENTER);
        fakeDesktop.add(taskbar, BorderLayout.SOUTH);

        stage.add(splash, "SPLASH");
        stage.add(inGameMenu, "MENU");
        stage.add(rebootScreen, "REBOOT");
        stage.add(fakeDesktop, "DESKTOP");

        fsWin.setVisible(true);
        cards.show(stage, "SPLASH");

        // Через 2.5 секунды после заставки открываем меню самой игры
        Timer t1 = new Timer(2500, e -> cards.show(stage, "MENU"));
        t1.setRepeats(false);
        t1.start();

        // При нажатии "Играть" в меню игры -> Ошибка Windows с рандомным кодом -> Перезагрузка -> Рабочий стол
        btnStartStory.addActionListener(e -> {
            String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
            Random rnd = new Random();
            String code = "" + chars.charAt(rnd.nextInt(26)) + chars.charAt(rnd.nextInt(26)) + (100000000 + rnd.nextInt(899999999));

            JOptionPane.showMessageDialog(fsWin,
                "Критическая ошибка приложения (" + game.title + ".exe)\n\n" +
                "Игровые файлы повреждены или отсутствуют системные библиотеки DirectX.\n" +
                "Код ошибки Windows: " + code + "\n\n" +
                "Система будет принудительно перезагружена для восстановления.",
                "Ошибка Windows — Критический сбой", JOptionPane.ERROR_MESSAGE);

            cards.show(stage, "REBOOT");
            Timer tReboot = new Timer(2800, ev -> cards.show(stage, "DESKTOP"));
            tReboot.setRepeats(false);
            tReboot.start();
        });

        // Клик по ярлыку Danek Games на фейковом рабочем столе -> Раскрытие пранка!
        shortcut.addActionListener(e -> {
            JOptionPane.showMessageDialog(fsWin,
                "🎉 ХА-ХА! ЭТО БЫЛ ПРАНК! 🎉\n\n" +
                "Твой компьютер в полном порядке, ничего не сломалось и не перезагружалось!\n" +
                "Розыгрыш подготовлен в Danek Games Launcher.",
                "Пранк раскрыт!", JOptionPane.INFORMATION_MESSAGE);
            fsWin.dispose();
            setVisible(true);
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DanekLauncher().setVisible(true));
    }
}
