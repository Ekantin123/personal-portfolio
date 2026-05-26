import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// ─────────────────────────────────────────────────────────────
//  FOODYY SUPPORT CHATBOT  –  Version 1  (Original)
//  Options: Cancel Order | Delivery Time | Return/Refund | Other
//  Requires: Java 11+
//  Run: javac FoodyyChatBotV1.java && java FoodyyChatBotV1
// ─────────────────────────────────────────────────────────────

public class FoodyyChatBotV1 extends JFrame {

    // ── Brand colours ───────────────────────────────────────
    static final Color BRAND        = new Color(0xFF5733);
    static final Color BRAND_DARK   = new Color(0xE04020);
    static final Color BRAND_LIGHT  = new Color(0xFFF0EC);
    static final Color BRAND_ORANGE = new Color(0xFF8C42);
    static final Color BG           = new Color(0xF9F4F2);
    static final Color WHITE        = Color.WHITE;
    static final Color GRAY_200     = new Color(0xE8E4E0);
    static final Color GRAY_400     = new Color(0xB0A99F);
    static final Color GRAY_600     = new Color(0x756E67);
    static final Color TEXT         = new Color(0x2C2420);
    static final Color RED_COLOR       = new Color(0x2ECC71);

    // ── Support email ───────────────────────────────────────
    static final String SUPPORT_EMAIL = "support@foodyy.in";

    // ── Simulated order info ────────────────────────────────
    static final String ORDER_NUM  = "#FDY-" + (10000 + (int)(Math.random() * 90000));

    // ── UI components ───────────────────────────────────────
    private JPanel     messagesPanel;
    private JScrollPane scrollPane;
    private JTextField inputField;
    private JButton    sendBtn;
    private JPanel     bottomPanel;
    private JPanel     quickRepliesPanel;
    private JButton    uploadBtn;
    private JPanel     typingRow;

    // ── State ───────────────────────────────────────────────
    private boolean awaitingImage = false;
    private List<String[]> conversationHistory = new ArrayList<>();

    // ════════════════════════════════════════════════════════
    //  ENTRY POINT
    // ════════════════════════════════════════════════════════
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new FoodyyChatBotV1().setVisible(true);
        });
    }

    // ════════════════════════════════════════════════════════
    //  CONSTRUCTOR
    // ════════════════════════════════════════════════════════
    public FoodyyChatBotV1() {
        setTitle("Help and Support");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 740);
        setMinimumSize(new Dimension(360, 600));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG);

        add(buildHeader(),   BorderLayout.NORTH);
        add(buildMessages(), BorderLayout.CENTER);
        add(buildBottom(),   BorderLayout.SOUTH);

        // Show welcome after short delay
        Timer timer = new Timer(500, e -> showWelcome());
        timer.setRepeats(false);
        timer.start();
    }

    // ════════════════════════════════════════════════════════
    //  HEADER  (with burger logo)
    // ════════════════════════════════════════════════════════
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, BRAND, getWidth(), 0, BRAND_ORANGE);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        header.setPreferredSize(new Dimension(420, 72));
        header.setBorder(new EmptyBorder(12, 16, 12, 16));

        // Burger emoji avatar circle
        JPanel avatarCircle = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 60));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 120));
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(1, 1, getWidth() - 2, getHeight() - 2);
                g2.dispose();
            }
        };
        avatarCircle.setOpaque(false);
        avatarCircle.setPreferredSize(new Dimension(46, 46));
        JLabel burgerLabel = new JLabel("🍴");
        burgerLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        avatarCircle.add(burgerLabel);

        // Brand name + status
        JPanel infoPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        infoPanel.setOpaque(false);
        infoPanel.setBorder(new EmptyBorder(0, 12, 0, 0));

        JLabel nameLabel = new JLabel("FOODY");
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        nameLabel.setForeground(WHITE);

        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        statusRow.setOpaque(false);

        JLabel greenDot = new JLabel("● ");
        greenDot.setFont(new Font("SansSerif", Font.PLAIN, 10));
        greenDot.setForeground(new Color(0xA8F0C6));

        JLabel statusText = new JLabel("Online");
        statusText.setFont(new Font("SansSerif", Font.PLAIN, 11));
        statusText.setForeground(new Color(255, 255, 255, 210));

        statusRow.add(greenDot);
        statusRow.add(statusText);
        infoPanel.add(nameLabel);
        infoPanel.add(statusRow);

        // Reset button
        JButton resetBtn = new JButton("↩ Main Menu");
        resetBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        resetBtn.setForeground(WHITE);
        resetBtn.setBackground(new Color(255, 255, 255, 40));
        resetBtn.setBorder(new CompoundBorder(
            new LineBorder(new Color(255, 255, 255, 80), 1, true),
            new EmptyBorder(5, 10, 5, 10)
        ));
        resetBtn.setOpaque(false);
        resetBtn.setContentAreaFilled(false);
        resetBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        resetBtn.setFocusPainted(false);
        resetBtn.addActionListener(e -> resetChat());

        JPanel leftSide = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftSide.setOpaque(false);
        leftSide.add(avatarCircle);
        leftSide.add(infoPanel);

        header.add(leftSide,  BorderLayout.WEST);
        header.add(resetBtn,  BorderLayout.EAST);
        return header;
    }

    // ════════════════════════════════════════════════════════
    //  MESSAGES SCROLL AREA
    // ════════════════════════════════════════════════════════
    private JScrollPane buildMessages() {
        messagesPanel = new JPanel();
        messagesPanel.setLayout(new BoxLayout(messagesPanel, BoxLayout.Y_AXIS));
        messagesPanel.setBackground(BG);
        messagesPanel.setBorder(new EmptyBorder(16, 12, 8, 12));

        scrollPane = new JScrollPane(messagesPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BG);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }

    // ════════════════════════════════════════════════════════
    //  BOTTOM INPUT + QUICK REPLIES
    // ════════════════════════════════════════════════════════
    private JPanel buildBottom() {
        bottomPanel = new JPanel(new BorderLayout(0, 6));
        bottomPanel.setBackground(WHITE);
        bottomPanel.setBorder(new CompoundBorder(
            new MatteBorder(1, 0, 0, 0, GRAY_200),
            new EmptyBorder(10, 12, 12, 12)
        ));

        // Quick reply chips row
        quickRepliesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        quickRepliesPanel.setBackground(WHITE);
        quickRepliesPanel.setVisible(false);

        // Upload button (shown only during return/refund)
        uploadBtn = makeChip("📷  Upload Parcel Photo", BRAND, BRAND_LIGHT);
        uploadBtn.setVisible(false);
        uploadBtn.addActionListener(e -> openImageChooser());

        // Text input + send button
        JPanel inputRow = new JPanel(new BorderLayout(8, 0));
        inputRow.setBackground(WHITE);

        inputField = new JTextField();
        inputField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        inputField.setForeground(TEXT);
        inputField.setBackground(new Color(0xFAF9F8));
        inputField.setBorder(new CompoundBorder(
            new LineBorder(GRAY_200, 1, true),
            new EmptyBorder(9, 14, 9, 14)
        ));
        inputField.addActionListener(e -> sendUserMessage());

        sendBtn = new JButton("➤") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, BRAND, 0, getHeight(), BRAND_ORANGE);
                g2.setPaint(gp);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        sendBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        sendBtn.setForeground(WHITE);
        sendBtn.setPreferredSize(new Dimension(42, 42));
        sendBtn.setBorderPainted(false);
        sendBtn.setContentAreaFilled(false);
        sendBtn.setOpaque(false);
        sendBtn.setFocusPainted(false);
        sendBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        sendBtn.addActionListener(e -> sendUserMessage());

        inputRow.add(inputField, BorderLayout.CENTER);
        inputRow.add(sendBtn,    BorderLayout.EAST);

        JPanel uploadRow = new JPanel(new BorderLayout());
        uploadRow.setBackground(WHITE);
        uploadRow.add(uploadBtn, BorderLayout.WEST);

        bottomPanel.add(quickRepliesPanel, BorderLayout.NORTH);
        bottomPanel.add(uploadRow,         BorderLayout.CENTER);
        bottomPanel.add(inputRow,          BorderLayout.SOUTH);
        return bottomPanel;
    }

    // ════════════════════════════════════════════════════════
    //  WELCOME MESSAGE  (4 main options)
    // ════════════════════════════════════════════════════════
    private void showWelcome() {
        addBotMessage("Hey there! 👋 Welcome to Foodyy Support!\n\n" +
            "I'm your AI assistant —\n" +
            "What can I help you with today?" );

        showQuickReplies(new String[][]{
            {"", "Cancel my order",  "cancel"},
            {"", "Delivery time",    "time"},
            {"", "Return / Refund",  "return"},
            {"", "issue related to order",      "other"}
            
        });
    }

    // ════════════════════════════════════════════════════════
    //  TOPIC HANDLER
    // ════════════════════════════════════════════════════════
    private void processTopic(String topic) {
        hideQuickReplies();
        uploadBtn.setVisible(false);

        new Thread(() -> {
            sleep(700);

            switch (topic) {

                // ── CANCEL ORDER ─────────────────────────────
                case "cancel":
                    SwingUtilities.invokeLater(() -> {
                        addBotMessage(" Are you sure you want to cancel it?\n\n" +
                            "• Orders in preparation... may charge you a cancellation fee\n" +
                            "• Refund takes 3–5 business days if already charged\n\n" +
                            orderCardText());
                        sleep(400);
                        addBotMessage("Do you want to proceed with cancellation or keep the order?");
                        showQuickReplies(new String[][]{
                            {"✅", "Yes, cancel it", "confirm_cancel"},
                            {"↩️", "Keep my order",  "keep_order"}
                        });
                    });
                    break;

                // ── DELIVERY TIME ─────────────────────────────
                case "time":
                    SwingUtilities.invokeLater(() -> {
                        addBotMessage("Here is your order status! \n\n" + orderCardText());
                        sleep(400);
                        addBotMessage("🛵 Your delivery partner Ravi is on the way!\n\n" +
                            "⏱  Estimated arrival: 10–12 minutes\n" +
                            "📍 Current location: 1.3 km away\n\n" +
                            "");
                        showQuickReplies(new String[][]{
                            {"📍", " live tracking link", "tracking"},
                            {"📞", "Call delivery partner", "call_partner"},
                           
                        });
                    });
                    break;

                // ── RETURN / REFUND ───────────────────────────
                case "return":
                    SwingUtilities.invokeLater(() -> {
                        addBotMessage("Sorry to hear that! 😔\n\n" +
                            "To process your return or refund, You'll need a to upload a photo of the parcel/item.\n\n" +
                            "Please upload a clear image showing the issue\n" +
                            "(damaged item, wrong order, etc.).\n\n" +
                            orderCardText());
                        awaitingImage = true;
                        uploadBtn.setVisible(true);
                        bottomPanel.revalidate();
                    });
                    break;

                // ── OTHER ISSUE ───────────────────────────────
                case "other":
                    SwingUtilities.invokeLater(() -> {
                        addBotMessage("No worries! 😊 You can type your issue below and I'll do my best to help you.\n\n" +
                            "Alternatively, you can reach our customer care team directly:\n\n" +
                            "📧  " + SUPPORT_EMAIL + "\n" +
                            "🕐  Response time: 2–4 business hours\n\n" +
                            "Please mention your Order ID (" + ORDER_NUM + ") in the subject line.");
                        showQuickReplies(new String[][]{
                            {"🎧", "Talk to an Agent", "escalate"},
                            {"🏠", "Back to main menu", "reset"}
                        });
                    });
                    break;

                // ── CONFIRM CANCEL ────────────────────────────
                case "confirm_cancel":
                    SwingUtilities.invokeLater(() -> {
                        addBotMessage("✅ Your order has been successfully cancelled!\n\n" +
                            "💸 Refund of ₹620 will be credited to your original\n" +
                            "    payment method within 3–5 business days.\n\n" +
                            "Is there anything else I can help you with?");
                        showQuickReplies(new String[][]{
                            {"🏠", "Back to main menu",   "reset"},
                            {"⭐", "Rate this experience", "rate"}
                        });
                    });
                    break;

                // ── KEEP ORDER ────────────────────────────────
                case "keep_order":
                    SwingUtilities.invokeLater(() -> {
                        addBotMessage("Great choice! 🎉 Your order is still on its way.\n\n" +
                            "Is there anything else I can help you with?");
                        showQuickReplies(new String[][]{
                            {"⏱", "Delivery time", "time"},
                            {"💬", "Other issue",   "other"},
                             {"💬", "No thanks",   "other"},
                        });
                    });
                    break;

                // ── TRACKING ─────────────────────────────────
                case "tracking":
                    SwingUtilities.invokeLater(() -> {
                        String tid = "FDY-" + (10000 + (int)(Math.random() * 90000));
                        addBotMessage("📍 Here is your live tracking link:\n\n" +
                            "foodyy.app/track/" + tid + "\n\n" +
                            "You can also track directly in the Foodyy app:\n" +
                            "My Orders → Track");
                    });
                    break;

                // ── CALL DELIVERY PARTNER ─────────────────────
                case "call_partner":
                    SwingUtilities.invokeLater(() -> {
                        addBotMessage("📞 Connecting you to your delivery partner Ravi...\n\n" +
                            "His number: +91 98XX XXXX XX (masked for privacy)\n\n" +
                            "You can also call via the Foodyy app.\n\n" +
                            "Need more help?");
                        showQuickReplies(new String[][]{
                            {"🎧", "Talk to an Agent", "escalate"},
                            {"🏠", "Main menu",        "reset"}
                        });
                    });
                    break;

                // ── ESCALATE TO CUSTOMER CARE ─────────────────
                case "escalate":
                    SwingUtilities.invokeLater(() -> {
                        addBotMessage("🎧 Connecting you to Customer Care...\n\n" +
                            "An agent will assist you shortly.\n" +
                            "Average wait time: 2–3 minutes.\n\n" +
                            "You can also email us anytime:\n" +
                            "📧  " + SUPPORT_EMAIL);
                    });
                    break;

                // ── RATE EXPERIENCE ───────────────────────────
                case "rate":
                    SwingUtilities.invokeLater(() -> {
                        addBotMessage("⭐ Thank you for rating us!\n\n" +
                            "Your feedback helps us improve Foodyy for everyone.\n" +
                            "Have a delicious day! 🍔");
                    });
                    break;

                // ── RESET ─────────────────────────────────────
                case "reset":
                    SwingUtilities.invokeLater(() -> resetChat());
                    break;

                // ── FALLBACK ──────────────────────────────────
                default:
                    callClaudeAPI("The user selected: " + topic + ". Respond helpfully as Foodyy support.");
                    break;
            }
        }).start();
    }

    // ════════════════════════════════════════════════════════
    //  SEND FREE-TEXT MESSAGE
    // ════════════════════════════════════════════════════════
    private void sendUserMessage() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) return;
        inputField.setText("");
        addUserMessage(text);
        conversationHistory.add(new String[]{"user", text});
        callClaudeAPI(null);
    }

    // ════════════════════════════════════════════════════════
    //  CLAUDE API  (no API key needed in claude.ai artifacts)
    // ════════════════════════════════════════════════════════
    private void callClaudeAPI(String overridePrompt) {
        sendBtn.setEnabled(false);
        addTypingIndicator();

        new Thread(() -> {
            sleep(900);
            try {
                List<String[]> msgs = new ArrayList<>(conversationHistory);
                if (overridePrompt != null) msgs.add(new String[]{"user", overridePrompt});

                // Build messages JSON manually (no external lib needed)
                StringBuilder msgJson = new StringBuilder("[");
                for (int i = 0; i < msgs.size(); i++) {
                    String[] m = msgs.get(i);
                    String content = m[1]
                        .replace("\\", "\\\\")
                        .replace("\"", "\\\"")
                        .replace("\n", "\\n")
                        .replace("\r", "\\r");
                    msgJson.append("{\"role\":\"").append(m[0])
                           .append("\",\"content\":\"").append(content).append("\"}");
                    if (i < msgs.size() - 1) msgJson.append(",");
                }
                msgJson.append("]");

                String body = "{"
                    + "\"model\":\"claude-sonnet-4-20250514\","
                    + "\"max_tokens\":500,"
                    + "\"system\":\"You are Foodyy Support AI — a warm, efficient food delivery support assistant in India. "
                    + "Support email: " + SUPPORT_EMAIL + ". User is from Jaipur, Rajasthan. "
                    + "Use the ₹ symbol for currency. Keep replies under 3 short lines. "
                    + "Always empathise first. If unsure, suggest emailing " + SUPPORT_EMAIL + ".\","
                    + "\"messages\":" + msgJson
                    + "}";

                URL url = new URL("https://api.anthropic.com/v1/messages");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(body.getBytes(StandardCharsets.UTF_8));
                }

                int code = conn.getResponseCode();
                InputStream is = (code >= 200 && code < 300)
                    ? conn.getInputStream()
                    : conn.getErrorStream();

                StringBuilder resp = new StringBuilder();
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(is, StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) resp.append(line);
                }

                String reply = extractText(resp.toString());

                SwingUtilities.invokeLater(() -> {
                    removeTypingIndicator();
                    conversationHistory.add(new String[]{"assistant", reply});
                    addBotMessage(reply);
                    sendBtn.setEnabled(true);
                });

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    removeTypingIndicator();
                    addBotMessage("Oops! Something went wrong. 😔\n\n" +
                        "Please email us at:\n📧  " + SUPPORT_EMAIL +
                        "\n\nWe'll get back to you within 2–4 hours.");
                    sendBtn.setEnabled(true);
                });
            }
        }).start();
    }

    // Extract "text" value from Anthropic JSON response
    private String extractText(String json) {
        String marker = "\"text\":\"";
        int start = json.indexOf(marker);
        if (start == -1) return "I'm here to help! Please email " + SUPPORT_EMAIL + " for assistance.";
        start += marker.length();
        StringBuilder sb = new StringBuilder();
        boolean esc = false;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (esc) {
                if      (c == 'n') sb.append('\n');
                else if (c == '"') sb.append('"');
                else if (c == '\\') sb.append('\\');
                else                sb.append(c);
                esc = false;
            } else if (c == '\\') {
                esc = true;
            } else if (c == '"') {
                break;
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    // ════════════════════════════════════════════════════════
    //  IMAGE UPLOAD
    // ════════════════════════════════════════════════════════
    private void openImageChooser() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Parcel Photo");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Images", "jpg", "jpeg", "png", "gif", "bmp"));
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            uploadBtn.setVisible(false);
            awaitingImage = false;
            addUserImageMessage(file);

            new Thread(() -> {
                sleep(1200);
                String ref = "REF-" + (100000 + (int)(Math.random() * 900000));
                SwingUtilities.invokeLater(() -> {
                    addBotMessage("📸 Photo received and verified!\n\n" +
                        "Return/Refund request raised.\n" +
                        "Reference ID: " + ref + "\n\n" +
                        "✅ Our quality team will review your case.\n" +
                        "💸 Refund (if approved): 3–5 business days\n" +
                        "📧 Updates sent to your registered email.\n\n" +
                        "Need to speak to someone?\n" +
                        "📧  " + SUPPORT_EMAIL);
                    showQuickReplies(new String[][]{
                        {"🎧", "Talk to an Agent",   "escalate"},
                        {"🏠", "Back to main menu",  "reset"}
                    });
                });
            }).start();
        }
    }

    // ════════════════════════════════════════════════════════
    //  BUBBLE: BOT MESSAGE
    // ════════════════════════════════════════════════════════
    private void addBotMessage(String text) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        row.setBackground(BG);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        // Burger avatar
        JPanel avatar = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, BRAND, 0, getHeight(), BRAND_ORANGE);
                g2.setPaint(gp);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        avatar.setOpaque(false);
        avatar.setPreferredSize(new Dimension(30, 30));
        JLabel emoji = new JLabel("🍔");
        emoji.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        avatar.add(emoji);

        // Bubble
        JPanel bubble = makeBubble(text, WHITE, TEXT, false);

        // Timestamp
        JLabel timeLabel = new JLabel(nowTime());
        timeLabel.setFont(new Font("SansSerif", Font.PLAIN, 10));
        timeLabel.setForeground(GRAY_400);

        JPanel col = new JPanel();
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setBackground(BG);
        bubble.setAlignmentX(Component.LEFT_ALIGNMENT);
        timeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        col.add(bubble);
        col.add(timeLabel);

        row.add(avatar);
        row.add(Box.createHorizontalStrut(8));
        row.add(col);

        appendMsg(row);
    }

    // ════════════════════════════════════════════════════════
    //  BUBBLE: USER MESSAGE
    // ════════════════════════════════════════════════════════
    private void addUserMessage(String text) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        row.setBackground(BG);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JPanel bubble    = makeBubble(text, BRAND, WHITE, true);
        JLabel timeLabel = new JLabel(nowTime());
        timeLabel.setFont(new Font("SansSerif", Font.PLAIN, 10));
        timeLabel.setForeground(GRAY_400);

        JPanel col = new JPanel();
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setBackground(BG);
        bubble.setAlignmentX(Component.RIGHT_ALIGNMENT);
        timeLabel.setAlignmentX(Component.RIGHT_ALIGNMENT);
        col.add(bubble);
        col.add(timeLabel);

        row.add(col);
        appendMsg(row);
    }

    // ════════════════════════════════════════════════════════
    //  BUBBLE: USER IMAGE
    // ════════════════════════════════════════════════════════
    private void addUserImageMessage(File file) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        row.setBackground(BG);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JPanel imgWrap = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, BRAND, 0, getHeight(), new Color(0xFF7A5C));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        imgWrap.setOpaque(false);
        imgWrap.setBorder(new EmptyBorder(7, 7, 7, 7));
        imgWrap.setMaximumSize(new Dimension(200, 190));

        try {
            BufferedImage img = ImageIO.read(file);
            if (img != null) {
                Image scaled = img.getScaledInstance(180, 145, Image.SCALE_SMOOTH);
                JLabel imgLabel = new JLabel(new ImageIcon(scaled));
                imgWrap.add(imgLabel, BorderLayout.CENTER);
            }
        } catch (IOException ex) {
            imgWrap.add(new JLabel("📷 " + file.getName()), BorderLayout.CENTER);
        }

        row.add(imgWrap);
        appendMsg(row);
    }

    // ════════════════════════════════════════════════════════
    //  TYPING INDICATOR  (three animated dots)
    // ════════════════════════════════════════════════════════
    private void addTypingIndicator() {
        typingRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        typingRow.setBackground(BG);
        typingRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        typingRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        typingRow.setName("TYPING");

        JPanel avatar = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, BRAND, 0, getHeight(), BRAND_ORANGE);
                g2.setPaint(gp);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        avatar.setOpaque(false);
        avatar.setPreferredSize(new Dimension(30, 30));
        JLabel em = new JLabel("🍔");
        em.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        avatar.add(em);

        JPanel dotWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 8));
        dotWrap.setBackground(WHITE);
        dotWrap.setBorder(new CompoundBorder(
            new LineBorder(GRAY_200, 1, true),
            new EmptyBorder(4, 10, 4, 10)
        ));

        for (int i = 0; i < 3; i++) {
            JPanel dot = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(GRAY_400);
                    g2.fillOval(0, 0, 8, 8);
                    g2.dispose();
                }
            };
            dot.setOpaque(false);
            dot.setPreferredSize(new Dimension(8, 8));
            dotWrap.add(dot);
        }

        typingRow.add(avatar);
        typingRow.add(Box.createHorizontalStrut(8));
        typingRow.add(dotWrap);
        appendMsg(typingRow);
    }

    private void removeTypingIndicator() {
        if (typingRow != null) {
            messagesPanel.remove(typingRow);
            messagesPanel.revalidate();
            messagesPanel.repaint();
            typingRow = null;
        }
    }

    // ════════════════════════════════════════════════════════
    //  QUICK REPLY CHIPS
    // ════════════════════════════════════════════════════════
    private void showQuickReplies(String[][] options) {
        quickRepliesPanel.removeAll();
        for (String[] opt : options) {
            String icon  = opt[0];
            String label = opt[1];
            String value = opt[2];
            JButton chip = makeChip(icon + "  " + label, BRAND, WHITE);
            chip.addActionListener(e -> {
                addUserMessage(icon + " " + label);
                hideQuickReplies();
                processTopic(value);
            });
            quickRepliesPanel.add(chip);
        }
        quickRepliesPanel.setVisible(true);
        bottomPanel.revalidate();
        bottomPanel.repaint();
    }

    private void hideQuickReplies() {
        quickRepliesPanel.setVisible(false);
        quickRepliesPanel.removeAll();
        bottomPanel.revalidate();
    }

    // ════════════════════════════════════════════════════════
    //  SHARED HELPERS
    // ════════════════════════════════════════════════════════

    // Rounded chip button
    private JButton makeChip(String label, Color fg, Color bg) {
        JButton btn = new JButton(label) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(BRAND.getRed(), BRAND.getGreen(), BRAND.getBlue(), 80));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 22, 22);
                g2.dispose();
            }
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setBorderPainted(true);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(7, 14, 7, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(BRAND_LIGHT); btn.repaint(); }
            public void mouseExited (MouseEvent e) { btn.setBackground(bg);          btn.repaint(); }
        });
        return btn;
    }

    // Rounded message bubble
    private JPanel makeBubble(String text, Color bg, Color fg, boolean isUser) {
        JTextArea area = new JTextArea(text);
        area.setFont(new Font("SansSerif", Font.PLAIN, 13));
        area.setForeground(fg);
        area.setBackground(bg);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setOpaque(false);
        area.setBorder(null);

        JPanel bubble = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (isUser) {
                    GradientPaint gp = new GradientPaint(0, 0, BRAND, 0, getHeight(), new Color(0xFF7A5C));
                    g2.setPaint(gp);
                } else {
                    g2.setColor(bg);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                if (!isUser) {
                    g2.setColor(GRAY_200);
                    g2.setStroke(new BasicStroke(0.5f));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        bubble.setOpaque(false);
        bubble.setBackground(bg);
        bubble.setBorder(new EmptyBorder(10, 14, 10, 14));
        bubble.setMaximumSize(new Dimension(265, Integer.MAX_VALUE));
        bubble.add(area, BorderLayout.CENTER);
        return bubble;
    }

    // Append a component to the message list + auto-scroll
    private void appendMsg(JComponent comp) {
        messagesPanel.add(comp);
        messagesPanel.add(Box.createVerticalStrut(6));
        messagesPanel.revalidate();
        messagesPanel.repaint();
        SwingUtilities.invokeLater(() -> {
            JScrollBar sb = scrollPane.getVerticalScrollBar();
            sb.setValue(sb.getMaximum());
        });
    }

    // Order card summary text
    private String orderCardText() {
        return "──────────────────\n" +
               "Order: " + ORDER_NUM + "\n" +
               "🍕 Pepperoni Pizza × 2\n" +
               "🥤 Coke 500ml × 1\n" +
               "💰 Total: ₹620  |  📍 Jaipur\n" +
               "──────────────────";
    }

    // Reset entire chat
    private void resetChat() {
        messagesPanel.removeAll();
        messagesPanel.revalidate();
        messagesPanel.repaint();
        conversationHistory.clear();
        awaitingImage = false;
        uploadBtn.setVisible(false);
        hideQuickReplies();
        inputField.setText("");
        Timer t = new Timer(300, e -> showWelcome());
        t.setRepeats(false);
        t.start();
    }

    private static String nowTime() {
        return LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));
    }

    private static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}
