package server;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import server.ServerAdminControl.NoticeMode;
import server.ServerAdminControl.ServerStatusSnapshot;
import utils.Logger;

/**
 * Java Swing desktop control panel for broadcasting global notices, adjusting server EXP, and triggering maintenance.
 */
public final class ServerControlFrame extends JFrame {

    private static ServerControlFrame activeFrame;

    private final transient ServerAdminControl control;
    private final JLabel onlineLabel = new JLabel();
    private final JLabel expLabel = new JLabel();
    private final JLabel maintenanceLabel = new JLabel();
    private final JLabel feedbackLabel = new JLabel("Sẵn sàng điều khiển server.");

    private final JTextArea noticeArea = new JTextArea(3, 36);
    private final JComboBox<NoticeChannelItem> noticeModeCombo = new JComboBox<>(new NoticeChannelItem[]{
        new NoticeChannelItem("Thông báo giữa màn hình + Chữ chạy", NoticeMode.POPUP_AND_MARQUEE),
        new NoticeChannelItem("Chỉ thông báo giữa màn hình", NoticeMode.POPUP_ONLY),
        new NoticeChannelItem("Chỉ chữ chạy trên đỉnh", NoticeMode.MARQUEE_ONLY)
    });

    private final SpinnerNumberModel expModel = new SpinnerNumberModel(
            Math.max(ServerAdminControl.MIN_EXP_RATE, Math.min(ServerAdminControl.MAX_EXP_RATE, Manager.RATE_EXP_SERVER)),
            ServerAdminControl.MIN_EXP_RATE,
            ServerAdminControl.MAX_EXP_RATE,
            1);
    private final JSpinner expSpinner = new JSpinner(expModel);
    private final JCheckBox announceExpCheck = new JCheckBox("Thông báo toàn server khi đổi EXP", true);

    private final SpinnerNumberModel maintenanceModel = new SpinnerNumberModel(
            30, 1, (int) ServerAdminControl.MAX_MAINTENANCE_SECONDS, 5);
    private final JSpinner maintenanceSpinner = new JSpinner(maintenanceModel);
    private final JButton countdownButton = new JButton("Bắt đầu bảo trì (đếm ngược)");
    private final JButton immediateButton = new JButton("Bảo trì ngay");

    private final Timer refreshTimer;

    private ServerControlFrame(ServerAdminControl control) {
        super(ServerManager.NAME_SERVER + " - Bảng điều khiển Server");
        this.control = control;
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmHideWindow();
            }
        });

        setLayout(new BorderLayout(10, 10));
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        root.add(buildStatusPanel(), BorderLayout.NORTH);
        root.add(buildControlsPanel(), BorderLayout.CENTER);
        root.add(buildFeedbackBar(), BorderLayout.SOUTH);
        add(root, BorderLayout.CENTER);

        this.refreshTimer = new Timer(1000, e -> refreshStatus());
        this.refreshTimer.start();
        refreshStatus();

        pack();
        setMinimumSize(new Dimension(560, 480));
        setLocationRelativeTo(null);
    }

    /** Opens the control window on desktop JVMs; skips safely in headless or test environments. */
    public static void launchIfDesktopSupported() {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        SwingUtilities.invokeLater(() -> {
            try {
                if (activeFrame == null) {
                    activeFrame = new ServerControlFrame(ServerAdminControl.DEFAULT);
                }
                activeFrame.setVisible(true);
            } catch (Exception e) {
                Logger.error("Không thể mở giao diện điều khiển Java: " + e.getMessage() + "\n");
            }
        });
    }

    /** Closes and cleans up the Swing control window when the server shuts down. */
    public static void disposeIfOpen() {
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        SwingUtilities.invokeLater(() -> {
            if (activeFrame != null) {
                activeFrame.refreshTimer.stop();
                activeFrame.dispose();
                activeFrame = null;
            }
        });
    }

    private JPanel buildStatusPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Trạng thái máy chủ (" + ServerManager.IP + ":" + ServerManager.PORT + ")"));
        Font bold = onlineLabel.getFont().deriveFont(Font.BOLD);
        onlineLabel.setFont(bold);
        expLabel.setFont(bold);
        maintenanceLabel.setFont(bold);
        panel.add(onlineLabel);
        panel.add(expLabel);
        panel.add(maintenanceLabel);
        return panel;
    }

    private JPanel buildControlsPanel() {
        JPanel container = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 10, 0);

        gbc.gridy = 0;
        container.add(buildNoticeSection(), gbc);
        gbc.gridy = 1;
        container.add(buildExpSection(), gbc);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        container.add(buildMaintenanceSection(), gbc);
        return container;
    }

    private JPanel buildNoticeSection() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("1. Thông báo toàn server"));

        noticeArea.setLineWrap(true);
        noticeArea.setWrapStyleWord(true);
        panel.add(new JScrollPane(noticeArea), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        actions.add(new JLabel("Hình thức:"));
        actions.add(noticeModeCombo);
        JButton sendBtn = new JButton("Gửi thông báo");
        sendBtn.addActionListener(e -> handleSendNotice());
        actions.add(sendBtn);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildExpSection() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("2. Chỉnh EXP toàn server (x1 - x100)"));

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        topRow.add(new JLabel("Hệ số EXP:"));
        expSpinner.setPreferredSize(new Dimension(70, 26));
        topRow.add(expSpinner);
        for (int preset : new int[]{1, 2, 5, 10, 20, 50}) {
            JButton btn = new JButton("x" + preset);
            btn.addActionListener(e -> expSpinner.setValue(preset));
            topRow.add(btn);
        }
        panel.add(topRow, BorderLayout.NORTH);

        JPanel bottomRow = new JPanel(new BorderLayout());
        bottomRow.add(announceExpCheck, BorderLayout.WEST);
        JButton applyBtn = new JButton("Áp dụng EXP");
        applyBtn.addActionListener(e -> handleApplyExp());
        bottomRow.add(applyBtn, BorderLayout.EAST);
        panel.add(bottomRow, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildMaintenanceSection() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("3. Bảo trì server"));

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row.add(new JLabel("Đếm ngược (giây):"));
        maintenanceSpinner.setPreferredSize(new Dimension(80, 26));
        row.add(maintenanceSpinner);

        int[] presets = {30, 60, 300};
        String[] labels = {"30 giây", "1 phút", "5 phút"};
        for (int idx = 0; idx < presets.length; idx++) {
            int sec = presets[idx];
            JButton btn = new JButton(labels[idx]);
            btn.addActionListener(e -> maintenanceSpinner.setValue(sec));
            row.add(btn);
        }
        panel.add(row, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        countdownButton.addActionListener(e -> handleStartCountdown());
        immediateButton.setForeground(new Color(165, 25, 25));
        immediateButton.addActionListener(e -> handleImmediateMaintenance());
        buttons.add(countdownButton);
        buttons.add(immediateButton);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildFeedbackBar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        feedbackLabel.setForeground(new Color(20, 90, 50));
        panel.add(feedbackLabel);
        return panel;
    }

    private void handleSendNotice() {
        NoticeChannelItem selected = (NoticeChannelItem) noticeModeCombo.getSelectedItem();
        NoticeMode mode = selected != null ? selected.mode : NoticeMode.POPUP_AND_MARQUEE;
        String text = noticeArea.getText();
        if (!control.sendServerNotice(text, mode)) {
            showFeedback("Vui lòng nhập nội dung thông báo hợp lệ (1-" + ServerAdminControl.MAX_NOTICE_LENGTH + " ký tự).", true);
            return;
        }
        noticeArea.setText("");
        showFeedback("Đã gửi thông báo toàn server.", false);
    }

    private void handleApplyExp() {
        int rate = ((Number) expSpinner.getValue()).intValue();
        boolean announce = announceExpCheck.isSelected();
        if (!control.updateExpRate(rate, announce)) {
            showFeedback("Hệ số EXP phải nằm trong khoảng "
                    + ServerAdminControl.MIN_EXP_RATE + ".." + ServerAdminControl.MAX_EXP_RATE + ".", true);
            return;
        }
        refreshStatus();
        showFeedback("Đã chỉnh EXP toàn server thành x" + rate + (announce ? " (đã thông báo)." : "."), false);
    }

    private void handleStartCountdown() {
        long seconds = ((Number) maintenanceSpinner.getValue()).longValue();
        if (!control.scheduleMaintenance(seconds)) {
            showFeedback("Không thể đặt bảo trì (đang bảo trì hoặc số giây không hợp lệ).", true);
            return;
        }
        refreshStatus();
        showFeedback("Đã bắt đầu đếm ngược bảo trì sau " + seconds + " giây.", false);
    }

    private void handleImmediateMaintenance() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Bạn chắc chắn muốn lưu dữ liệu và bảo trì tắt server NGAY LẬP TỨC?",
                "Xác nhận bảo trì ngay",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        showFeedback("Đang lưu dữ liệu và bảo trì ngay...", false);
        Thread shutdownThread = new Thread(control::maintainImmediately, "UI Immediate Maintenance");
        shutdownThread.start();
    }

    private void confirmHideWindow() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Ẩn bảng điều khiển? (Server vẫn tiếp tục chạy; muốn tắt server an toàn hãy dùng Bảo trì.)",
                "Đóng bảng điều khiển",
                JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            refreshTimer.stop();
            dispose();
            activeFrame = null;
        }
    }

    private void refreshStatus() {
        ServerStatusSnapshot snap = control.snapshot();
        onlineLabel.setText("Online: " + snap.onlinePlayers() + " | Sessions: " + snap.sessions());
        expLabel.setText("EXP: x" + snap.expRate());
        if (snap.running()) {
            maintenanceLabel.setText("Trạng thái: Đang bảo trì");
            maintenanceLabel.setForeground(new Color(165, 25, 25));
            countdownButton.setEnabled(false);
            immediateButton.setEnabled(false);
        } else if (snap.countingDown()) {
            maintenanceLabel.setText("Trạng thái: Bảo trì sau " + snap.remainingSeconds() + "s");
            maintenanceLabel.setForeground(new Color(180, 95, 0));
            countdownButton.setEnabled(false);
        } else {
            maintenanceLabel.setText("Trạng thái: Hoạt động");
            maintenanceLabel.setForeground(new Color(20, 110, 50));
            countdownButton.setEnabled(true);
            immediateButton.setEnabled(true);
        }
    }

    private void showFeedback(String message, boolean error) {
        feedbackLabel.setForeground(error ? new Color(165, 25, 25) : new Color(20, 90, 50));
        feedbackLabel.setText(message);
    }

    private record NoticeChannelItem(String label, NoticeMode mode) {
        @Override
        public String toString() {
            return label;
        }
    }
}
