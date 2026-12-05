import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class DanekLauncher extends JFrame {

    private static final String CONFIG_FILE = "danek_games.properties";
    private final Properties config = new Properties();
    private final Map<String, JPanel> gameCards = new HashMap<>();

    private String selectedId = "gtav";
    private boolean gta6Preloaded = false;

    private JLabel lblStatus, lblTitle, lblSub, lblPath;
    private JTextArea txtDesc;
    private JButton btnPlay, btnBrowse;

    static class GameInfo {
        String id, title, sub, status, size, desc;
        Color accent;

        GameInfo(String id, String title, String sub, String status, String size, String desc, Color accent) {
            this.id = id;
            this.title = title;
            this.sub = sub;
            this.status = status;
            this.size = size;
            this.desc = desc;
            this.accent = accent;
        }
    }

    private final GameInfo[] games = {
        new GameInfo("gtav", "Grand Theft Auto V", "Enhanced Edition • Story Mode & Online", "УСТАНОВЛЕНО", "112.4 ГБ",
            "Огромный солнечный мегаполис Лос-Сантос, дерзкие ограбления и переплетающиеся судьбы Майкла, Франклина и Тревора в главном экшене от Danek Games.", new Color(76, 175, 80)),
        new GameInfo("gtavi", "Grand Theft Auto VI", "Vice City & Leonida • Эксклюзив Danek Games", "ПРЕДЗАГРУЗКА", "185.0 ГБ",
            "Возвращение в неоновый Вайс-Сити. Самый масштабный, живой и детализированный открытый мир в истории серии с криминальной историей Люсии и Джейсона.", new Color(233, 30, 99)),
        new GameInfo("rdr2", "Red Dead Redemption 2", "Дикий Запад, 1899 год • Сюжет и Online", "УСТАНОВЛЕНО", "119.2 ГБ",
            "Эпическая история о чести, верности и выживании Артура Моргана на закате эпохи Дикого Запада среди суровых прерий, гор и зарождающихся городов.", new Color(211, 47, 47))
    };

    public DanekLauncher() {
        loadConfig();
        setTitle("Danek Games Launcher");
        setSize(1020, 620);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(new Color(14, 14, 16));
        setLayout(new BorderLayout());

        add(createTopBar(), BorderLayout.NORTH);
        add(createBody(), BorderLayout.CENTER);

        selectGame(games[0]);
    }

    private void loadConfig() {
        File f = new File(CONFIG_FILE);
        if (f.exists()) {
            try (FileInputStream fis = new FileInputStream(f)) {
                config.load(fis);
            } catch (IOException ignored) {}
        }
    }

    private void saveConfig() {
        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            config.store(fos, "Danek Games Launcher Paths");
        } catch (IOException ignored) {}
    }

    private JPanel createTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(20, 20, 24));
        top.setPreferredSize(new Dimension(1020, 76));
        top.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(40, 40, 48)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 13));
        left.setOpaque(false);

        // Отрисовка фирменного логотипа D★ в стиле Rockstar
        JPanel logo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 160, 0));
                g2.fillRoundRect(2, 2, 46, 46, 10, 10);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(2, 2, 46, 46, 10, 10);

                g2.setColor(new Color(17, 17, 17));
                g2.setFont(new Font("Arial Black", Font.BOLD, 30));
                g2.drawString("D", 10, 36);
                g2.setFont(new Font("SansSerif", Font.BOLD, 14));
                g2.drawString("★", 32, 42);
            }
        };
        logo.setPreferredSize(new Dimension(50, 50));
        logo.setOpaque(false);
        left.add(logo);

        JLabel brand = new JLabel("DANEK GAMES");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 18));
        brand.setForeground(Color.WHITE);
        left.add(brand);

        JLabel navGames = new JLabel("   ИГРЫ");
        navGames.setFont(new Font("Segoe UI", Font.BOLD, 13));
        navGames.setForeground(new Color(255, 160, 0));
        left.add(navGames);

        JPanel right = new JPanel(new GridLayout(2, 1));
        right.setBackground(new Color(28, 28, 34));
        right.setBorder(new EmptyBorder(8, 16, 8, 16));
        JLabel nick = new JLabel("★ Danek_Official", SwingConstants.RIGHT);
        nick.setFont(new Font("Segoe UI", Font.BOLD, 13));
        nick.setForeground(new Color(255, 160, 0));
        JLabel stat = new JLabel("● В сети • Social Club", SwingConstants.RIGHT);
        stat.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        stat.setForeground(new Color(76, 175, 80));
        right.add(nick);
        right.add(stat);

        JPanel rightWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 14));
        rightWrap.setOpaque(false);
        rightWrap.add(right);

        top.add(left, BorderLayout.WEST);
        top.add(rightWrap, BorderLayout.EAST);
        return top;
    }
    private JPanel createBody() {
        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(new Color(14, 14, 16));

        // Левая колонка библиотеки
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(18, 18, 22));
        sidebar.setPreferredSize(new Dimension(290, 540));
        sidebar.setBorder(new EmptyBorder(20, 14, 20, 14));

        JLabel libTitle = new JLabel("МОЯ БИБЛИОТЕКА (3)");
        libTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        libTitle.setForeground(new Color(120, 120, 130));
        libTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(libTitle);
        sidebar.add(Box.createVerticalStrut(12));

        for (GameInfo g : games) {
            JPanel card = new JPanel(new BorderLayout());
            card.setBackground(new Color(24, 24, 30));
            card.setMaximumSize(new Dimension(262, 58));
            card.setBorder(new EmptyBorder(10, 14, 10, 14));
            card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            JLabel t = new JLabel(g.title);
            t.setFont(new Font("Segoe UI", Font.BOLD, 13));
            t.setForeground(Color.WHITE);

            JLabel s = new JLabel(g.status);
            s.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            s.setForeground(g.accent);

            card.add(t, BorderLayout.NORTH);
            card.add(s, BorderLayout.SOUTH);

            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    selectGame(g);
                }
            });

            gameCards.put(g.id, card);
            sidebar.add(card);
            sidebar.add(Box.createVerticalStrut(8));
        }

        // Правая рабочая область
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(new Color(14, 14, 16));
        content.setBorder(new EmptyBorder(36, 44, 36, 44));

        JPanel infoTop = new JPanel();
        infoTop.setLayout(new BoxLayout(infoTop, BoxLayout.Y_AXIS));
        infoTop.setOpaque(false);

        lblStatus = new JLabel();
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblStatus.setForeground(new Color(255, 160, 0));

        lblTitle = new JLabel();
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 34));
        lblTitle.setForeground(Color.WHITE);

        lblSub = new JLabel();
        lblSub.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblSub.setForeground(new Color(255, 160, 0));

        txtDesc = new JTextArea();
        txtDesc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtDesc.setForeground(new Color(190, 190, 200));
        txtDesc.setBackground(new Color(14, 14, 16));
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setEditable(false);
        txtDesc.setMaximumSize(new Dimension(600, 100));
        txtDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblPath = new JLabel();
        lblPath.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblPath.setForeground(new Color(110, 110, 120));

        infoTop.add(lblStatus);
        infoTop.add(Box.createVerticalStrut(8));
        infoTop.add(lblTitle);
        infoTop.add(Box.createVerticalStrut(6));
        infoTop.add(lblSub);
        infoTop.add(Box.createVerticalStrut(18));
        infoTop.add(txtDesc);
        infoTop.add(Box.createVerticalStrut(16));
        infoTop.add(lblPath);

        // Нижние кнопки действия
        JPanel bottomBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        bottomBtns.setOpaque(false);

        btnPlay = new JButton("ИГРАТЬ");
        btnPlay.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnPlay.setBackground(new Color(255, 160, 0));
        btnPlay.setForeground(Color.BLACK);
        btnPlay.setFocusPainted(false);
        btnPlay.setPreferredSize(new Dimension(220, 52));
        btnPlay.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnPlay.addActionListener(e -> handlePlay());

        btnBrowse = new JButton("УКАЗАТЬ .EXE ИГРЫ");
        btnBrowse.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnBrowse.setBackground(new Color(34, 34, 42));
        btnBrowse.setForeground(Color.WHITE);
        btnBrowse.setFocusPainted(false);
        btnBrowse.setPreferredSize(new Dimension(190, 52));
        btnBrowse.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnBrowse.addActionListener(e -> browseExe());

        bottomBtns.add(btnPlay);
        bottomBtns.add(btnBrowse);

        content.add(infoTop, BorderLayout.NORTH);
        content.add(bottomBtns, BorderLayout.SOUTH);

        body.add(sidebar, BorderLayout.WEST);
        body.add(content, BorderLayout.CENTER);
        return body;
    }

    private void selectGame(GameInfo g) {
        selectedId = g.id;
        for (Map.Entry<String, JPanel> entry : gameCards.entrySet()) {
            entry.getValue().setBackground(entry.getKey().equals(g.id) ? new Color(36, 36, 46) : new Color(24, 24, 30));
        }

        lblStatus.setText(g.status + "  •  " + g.size);
        lblTitle.setText(g.title);
        lblSub.setText(g.sub);
        txtDesc.setText(g.desc);

        String path = config.getProperty(g.id);
        if (path != null && new File(path).exists()) {
            lblPath.setText("Привязанный файл: " + path);
            btnPlay.setText("ИГРАТЬ");
            btnPlay.setBackground(new Color(255, 160, 0));
            btnPlay.setForeground(Color.BLACK);
        } else {
            lblPath.setText("Файл игры (.exe) не привязан — нажмите «Указать .exe» или запустите демо");
            if (g.id.equals("gtavi") && !gta6Preloaded) {
                btnPlay.setText("ПРЕДЗАГРУЗКА");
                btnPlay.setBackground(new Color(233, 30, 99));
                btnPlay.setForeground(Color.WHITE);
            } else {
                btnPlay.setText("ИГРАТЬ");
                btnPlay.setBackground(new Color(255, 160, 0));
                btnPlay.setForeground(Color.BLACK);
            }
        }
    }

    private void browseExe() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Выберите .exe файл игры");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            config.setProperty(selectedId, chooser.getSelectedFile().getAbsolutePath());
            saveConfig();
            for (GameInfo g : games) if (g.id.equals(selectedId)) selectGame(g);
        }
    }

    private void handlePlay() {
        String path = config.getProperty(selectedId);
        if (path != null && new File(path).exists()) {
            try {
                File exe = new File(path);
                new ProcessBuilder(exe.getAbsolutePath()).directory(exe.getParentFile()).start();
                btnPlay.setText("В ИГРЕ...");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Ошибка запуска: " + ex.getMessage());
            }
            return;
        }

        if (selectedId.equals("gtavi") && !gta6Preloaded) {
            btnPlay.setEnabled(false);
            new Thread(() -> {
                for (int i = 0; i <= 100; i += 5) {
                    int p = i;
                    SwingUtilities.invokeLater(() -> btnPlay.setText("ЗАГРУЗКА: " + p + "%"));
                    try { Thread.sleep(80); } catch (InterruptedException ignored) {}
                }
                gta6Preloaded = true;
                SwingUtilities.invokeLater(() -> {
                    btnPlay.setEnabled(true);
                    selectGame(games[1]);
                });
            }).start();
        } else {
            JOptionPane.showMessageDialog(this,
                "Danek Social Club: Запуск " + lblTitle.getText() + "!\n" +
                "Чтобы запускать реальную игру с диска, нажми «УКАЗАТЬ .EXE ИГРЫ».",
                "Danek Games Launcher", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new DanekLauncher().setVisible(true));
    }
}
