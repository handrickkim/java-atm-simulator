import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

public class ShinhanAtmApp extends JFrame {
    private static final String SCREEN_WELCOME = "welcome";
    private static final String SCREEN_PIN = "pin";
    private static final String SCREEN_HOME = "home";

    private final Account account = new Account("신한은행", "시연 사용자", "000-000-000001", "0000", 1250000);
    private final AtmCashInventory cashInventory = new AtmCashInventory();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel rootPanel = new JPanel(cardLayout);

    private Language language = Language.KO;
    private SessionMedium sessionMedium = SessionMedium.CARD;
    private int pinFailCount = 0;

    private WelcomePanel welcomePanel;
    private PinPanel pinPanel;
    private HomePanel homePanel;

    public static void main(String[] args) {
        if (args.length > 0 && "--smoke-test".equals(args[0])) {
            runSmokeTest();
            return;
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                ShinhanAtmApp app = new ShinhanAtmApp();
                app.setVisible(true);
            }
        });
    }

    public ShinhanAtmApp() {
        setTitle("Shinhan ATM Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 640));
        setSize(1080, 680);
        setLocationRelativeTo(null);

        buildUi();
    }

    private void buildUi() {
        welcomePanel = new WelcomePanel();
        pinPanel = new PinPanel();
        homePanel = new HomePanel();

        rootPanel.add(welcomePanel, SCREEN_WELCOME);
        rootPanel.add(pinPanel, SCREEN_PIN);
        rootPanel.add(homePanel, SCREEN_HOME);

        add(rootPanel);
        showScreen(SCREEN_WELCOME);
    }

    private void showScreen(String screenName) {
        cardLayout.show(rootPanel, screenName);
    }

    private String txt(String korean, String english) {
        return language == Language.KO ? korean : english;
    }

    private void startSession(SessionMedium medium) {
        sessionMedium = medium;
        pinFailCount = 0;
        pinPanel.prepare();
        homePanel.refreshTexts();
        showScreen(SCREEN_PIN);
    }

    private void resetToWelcome() {
        pinFailCount = 0;
        pinPanel.clearInput();
        welcomePanel.refreshTexts();
        homePanel.refreshTexts();
        showScreen(SCREEN_WELCOME);
    }

    private void changeLanguage() {
        Object[] options = new Object[] { "한국어", "English" };
        int choice = JOptionPane.showOptionDialog(
            this,
            txt("언어를 선택하세요.", "Select a language."),
            txt("언어 변경", "Language"),
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            options,
            options[0]
        );

        if (choice == 0) {
            language = Language.KO;
        } else if (choice == 1) {
            language = Language.EN;
        } else {
            return;
        }

        welcomePanel.refreshTexts();
        pinPanel.refreshTexts();
        homePanel.refreshTexts();
    }

    private void submitPin() {
        String enteredPin = new String(pinPanel.pinField.getPassword());
        if (account.matchesPin(enteredPin)) {
            pinFailCount = 0;
            pinPanel.clearInput();
            homePanel.refreshTexts();
            showScreen(SCREEN_HOME);
            return;
        }

        pinFailCount++;
        pinPanel.clearInput();
        pinPanel.updateAttemptsText();

        if (pinFailCount >= 5) {
            showError(
                txt(
                    "비밀번호를 5회 잘못 입력하여 처음 화면으로 이동합니다.",
                    "Password was entered incorrectly 5 times. Returning to the first screen."
                )
            );
            resetToWelcome();
        } else {
            showError(
                txt(
                    "비밀번호가 틀렸습니다. 다시 입력하세요.",
                    "Incorrect PIN. Please try again."
                )
            );
        }
    }

    private void showWithdrawDialog() {
        JTextField amountField = new JTextField();
        JPanel panel = createFormPanel();
        panel.add(createFormLabel(txt("출금 금액(1,000원 단위)", "Withdrawal amount (KRW 1,000 unit)")));
        panel.add(amountField);

        int result = showConfirm(panel, txt("예금출금", "Cash Withdrawal"));
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        int amount = parseNumber(amountField.getText());
        if (amount <= 0 || amount % 1000 != 0) {
            showError(txt("출금 금액은 1,000원 단위의 양수여야 합니다.", "Withdrawal amount must be a positive multiple of KRW 1,000."));
            return;
        }

        if (!account.canWithdraw(amount)) {
            showError(txt("잔액이 부족합니다.", "Insufficient balance."));
            return;
        }

        Map<Integer, Integer> plan = cashInventory.calculateDispensePlan(amount);
        if (plan.isEmpty()) {
            showError(txt("ATM에 해당 금액을 지급할 지폐가 부족합니다.", "The ATM does not have enough bills for that amount."));
            return;
        }

        cashInventory.dispense(amount);
        account.withdraw(amount);
        homePanel.refreshTexts();

        StringBuilder builder = new StringBuilder();
        builder.append(txt("출금이 완료되었습니다.", "Withdrawal completed.")).append("\n");
        builder.append(txt("지급 지폐:", "Bills dispensed:")).append("\n");
        for (Map.Entry<Integer, Integer> entry : plan.entrySet()) {
            builder.append(" - ")
                .append(TransactionRecord.formatMoney(entry.getKey(), language))
                .append(" x ")
                .append(entry.getValue())
                .append("\n");
        }
        builder.append(txt("현재 잔액: ", "Current balance: "))
            .append(TransactionRecord.formatMoney(account.getBalance(), language));

        showInfo(builder.toString(), txt("예금출금", "Cash Withdrawal"));
    }

    private void showDepositMenuDialog() {
        Object[] options = new Object[] {
            txt("입금", "Deposit"),
            txt("무통장송금 생략 근거", "Why cash transfer is omitted"),
            txt("취소", "Cancel")
        };

        int choice = JOptionPane.showOptionDialog(
            this,
            txt("이 메뉴에서는 입금을 구현했고, 무통장송금은 구조 설명으로 남겼습니다.", "This menu implements deposit, while cash transfer is documented as omitted."),
            txt("입금/무통장송금", "Deposit / Cash Transfer"),
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            options,
            options[0]
        );

        if (choice == 0) {
            showDepositDialog();
        } else if (choice == 1) {
            showInfo(
                txt(
                    "무통장송금은 실제 ATM에서 현금 투입, 받는 계좌 검증, 수수료 정책, 지폐 인식 장치가 함께 필요합니다.\n이번 과제에서는 입금 기능을 우선 구현하고, 무통장송금은 보고서에 구조와 생략 근거를 남겼습니다.",
                    "Cash transfer without a bankbook requires bill insertion, account validation, fee rules, and bill recognition hardware.\nFor this assignment, deposit is implemented first, and cash transfer is documented with an omission reason in the report."
                ),
                txt("생략 근거", "Omission Reason")
            );
        }
    }

    private void showDepositDialog() {
        JTextField fiftyThousandField = new JTextField("0");
        JTextField tenThousandField = new JTextField("0");
        JTextField fiveThousandField = new JTextField("0");
        JTextField oneThousandField = new JTextField("0");

        JPanel panel = createFormPanel();
        panel.add(createFormLabel(txt("50,000원권 개수", "Count of KRW 50,000 bills")));
        panel.add(fiftyThousandField);
        panel.add(createFormLabel(txt("10,000원권 개수", "Count of KRW 10,000 bills")));
        panel.add(tenThousandField);
        panel.add(createFormLabel(txt("5,000원권 개수", "Count of KRW 5,000 bills")));
        panel.add(fiveThousandField);
        panel.add(createFormLabel(txt("1,000원권 개수", "Count of KRW 1,000 bills")));
        panel.add(oneThousandField);

        int result = showConfirm(panel, txt("입금", "Deposit"));
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        LinkedHashMap<Integer, Integer> notes = new LinkedHashMap<Integer, Integer>();
        notes.put(50000, parseNumber(fiftyThousandField.getText()));
        notes.put(10000, parseNumber(tenThousandField.getText()));
        notes.put(5000, parseNumber(fiveThousandField.getText()));
        notes.put(1000, parseNumber(oneThousandField.getText()));

        long depositTotal = 0;
        for (Map.Entry<Integer, Integer> entry : notes.entrySet()) {
            if (entry.getValue() < 0) {
                showError(txt("지폐 개수는 0 이상의 정수여야 합니다.", "Bill counts must be non-negative integers."));
                return;
            }
            depositTotal += (long) entry.getKey() * entry.getValue();
        }

        if (depositTotal <= 0) {
            showError(txt("입금액이 0원입니다. 지폐 수량을 입력하세요.", "The deposit amount is 0. Enter bill counts."));
            return;
        }

        if (depositTotal > Integer.MAX_VALUE - account.getBalance()
                || depositTotal > Integer.MAX_VALUE - cashInventory.getTotalCash()) {
            showError(txt("입금 한도를 초과했습니다.", "Deposit exceeds the simulator's numeric limit."));
            return;
        }
        int total = (int) depositTotal;
        cashInventory.deposit(notes);
        account.deposit(total);
        homePanel.refreshTexts();

        showInfo(
            txt("입금이 완료되었습니다.\n입금액: ", "Deposit completed.\nAmount: ")
                + TransactionRecord.formatMoney(total, language)
                + "\n"
                + txt("현재 잔액: ", "Current balance: ")
                + TransactionRecord.formatMoney(account.getBalance(), language),
            txt("입금", "Deposit")
        );
    }

    private void showTransferDialog() {
        JTextField targetField = new JTextField();
        JTextField amountField = new JTextField();

        JPanel panel = createFormPanel();
        panel.add(createFormLabel(txt("받는 계좌번호", "Destination account number")));
        panel.add(targetField);
        panel.add(createFormLabel(txt("이체 금액", "Transfer amount")));
        panel.add(amountField);

        int result = showConfirm(panel, txt("계좌이체", "Account Transfer"));
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String targetAccount = targetField.getText().trim();
        int amount = parseNumber(amountField.getText());

        if (!targetAccount.matches("[0-9]+(-[0-9]+)*")) {
            showError(txt("받는 계좌번호는 숫자와 하이픈으로 입력하세요.", "Enter a destination account number using digits and hyphens."));
            return;
        }

        if (account.isOwnAccount(targetAccount)) {
            showError(txt("자기 계좌로는 이체할 수 없습니다.", "You cannot transfer to the same account."));
            return;
        }

        if (amount <= 0) {
            showError(txt("이체 금액은 0보다 커야 합니다.", "Transfer amount must be greater than 0."));
            return;
        }

        if (!account.canWithdraw(amount)) {
            showError(txt("잔액이 부족하여 이체할 수 없습니다.", "Insufficient balance for transfer."));
            return;
        }

        account.transfer(amount, targetAccount);
        homePanel.refreshTexts();

        showInfo(
            txt("계좌이체가 완료되었습니다.\n받는 계좌: ", "Transfer completed.\nDestination: ")
                + targetAccount
                + "\n"
                + txt("이체 금액: ", "Amount: ")
                + TransactionRecord.formatMoney(amount, language)
                + "\n"
                + txt("현재 잔액: ", "Current balance: ")
                + TransactionRecord.formatMoney(account.getBalance(), language),
            txt("계좌이체", "Account Transfer")
        );
    }

    private void showBalanceDialog() {
        account.recordBalanceInquiry();
        homePanel.refreshTexts();

        String message = txt("은행: ", "Bank: ")
            + account.getBankName()
            + "\n"
            + txt("예금주: ", "Owner: ")
            + account.getOwnerName()
            + "\n"
            + txt("계좌번호: ", "Account: ")
            + account.getAccountNumber()
            + "\n"
            + txt("현재 잔액: ", "Current balance: ")
            + TransactionRecord.formatMoney(account.getBalance(), language);

        showInfo(message, txt("예금조회", "Balance Inquiry"));
    }

    private void showPassbookDialog() {
        List<TransactionRecord> records = account.getTransactionRecords();
        if (records.isEmpty()) {
            showInfo(
                txt("아직 정리할 거래내역이 없습니다.", "There is no transaction history to display yet."),
                txt("통장정리", "Passbook Update")
            );
            return;
        }

        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("Malgun Gothic", Font.PLAIN, 14));
        area.setBorder(new EmptyBorder(10, 10, 10, 10));

        StringBuilder history = new StringBuilder();
        history.append(txt("실제 통장 프린터 대신 화면에 거래내역을 출력합니다.", "Transaction history is shown on screen instead of a physical passbook printer."))
            .append("\n\n");
        for (TransactionRecord record : records) {
            history.append(record.format(language)).append("\n");
        }
        area.setText(history.toString());
        area.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(area);
        scrollPane.setPreferredSize(new Dimension(620, 320));

        JOptionPane optionPane = new JOptionPane(scrollPane, JOptionPane.INFORMATION_MESSAGE);
        JDialog dialog = optionPane.createDialog(this, txt("통장정리", "Passbook Update"));
        dialog.setModal(true);
        dialog.setVisible(true);
    }

    private void showUnsupportedFeature(String featureName, String reason) {
        showInfo(featureName + "\n\n" + reason, txt("생략한 기능", "Omitted Feature"));
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));
        return panel;
    }

    private JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Malgun Gothic", Font.PLAIN, 14));
        return label;
    }

    private int showConfirm(JPanel panel, String title) {
        return JOptionPane.showConfirmDialog(this, panel, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    }

    private void showInfo(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, txt("오류", "Error"), JOptionPane.ERROR_MESSAGE);
    }

    static int parseNumber(String input) {
        if (input == null || input.isBlank()) return 0;
        String value = input.trim();
        if (!value.matches("[0-9]+|[0-9]{1,3}(,[0-9]{3})+")) return -1;
        try {
            return Integer.parseInt(value.replace(",", ""));
        } catch (NumberFormatException exception) {
            return -1;
        }
    }

    private static void runSmokeTest() {
        Account smokeAccount = new Account("신한은행", "시연 사용자", "000-000-000001", "0000", 1250000);
        AtmCashInventory smokeInventory = new AtmCashInventory();

        Map<Integer, Integer> plan = smokeInventory.calculateDispensePlan(30000);
        if (plan.isEmpty()) {
            throw new IllegalStateException("Withdrawal plan should not be empty.");
        }

        smokeInventory.dispense(30000);
        smokeAccount.withdraw(30000);
        if (smokeAccount.getBalance() != 1220000) {
            throw new IllegalStateException("Unexpected balance after withdrawal.");
        }

        LinkedHashMap<Integer, Integer> depositNotes = new LinkedHashMap<Integer, Integer>();
        depositNotes.put(50000, 1);
        depositNotes.put(10000, 2);
        depositNotes.put(5000, 0);
        depositNotes.put(1000, 0);
        smokeInventory.deposit(depositNotes);
        smokeAccount.deposit(70000);
        if (smokeAccount.getBalance() != 1290000) {
            throw new IllegalStateException("Unexpected balance after deposit.");
        }

        smokeAccount.transfer(100000, "000-000-000002");
        if (smokeAccount.getBalance() != 1190000) {
            throw new IllegalStateException("Unexpected balance after transfer.");
        }

        smokeAccount.recordBalanceInquiry();
        if (smokeAccount.getTransactionRecords().size() != 4) {
            throw new IllegalStateException("Unexpected transaction count.");
        }

        System.out.println("SMOKE TEST PASSED");
        System.out.println("Final balance: " + TransactionRecord.formatMoney(smokeAccount.getBalance(), Language.KO));
        System.out.println("ATM cash total: " + TransactionRecord.formatMoney(smokeInventory.getTotalCash(), Language.KO));
    }

    private JButton createMainMenuButton() {
        JButton button = new JButton();
        button.setFont(new Font("Malgun Gothic", Font.BOLD, 22));
        button.setFocusPainted(false);
        button.setBackground(new Color(238, 242, 247));
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(165, 178, 205), 1),
            new EmptyBorder(16, 14, 16, 14)
        ));
        return button;
    }

    private JButton createUtilityButton() {
        JButton button = new JButton();
        button.setFont(new Font("Malgun Gothic", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBackground(new Color(240, 245, 255));
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(122, 140, 175), 1),
            new EmptyBorder(10, 12, 10, 12)
        ));
        return button;
    }

    private class WelcomePanel extends GradientPanel {
        private final JLabel titleLabel = new JLabel("", SwingConstants.CENTER);
        private final JLabel subtitleLabel = new JLabel("", SwingConstants.CENTER);
        private final JLabel accountLabel = new JLabel("", SwingConstants.CENTER);
        private final JLabel pinLabel = new JLabel("", SwingConstants.CENTER);
        private final JLabel noteLabel = new JLabel("", SwingConstants.CENTER);
        private final JButton cardButton = createUtilityButton();
        private final JButton passbookButton = createUtilityButton();
        private final JButton languageButton = createUtilityButton();

        private WelcomePanel() {
            setLayout(new GridBagLayout());

            JPanel content = new JPanel();
            content.setOpaque(false);
            content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
            content.setBorder(new EmptyBorder(40, 40, 40, 40));

            titleLabel.setFont(new Font("Malgun Gothic", Font.BOLD, 34));
            titleLabel.setForeground(Color.WHITE);
            titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            subtitleLabel.setFont(new Font("Malgun Gothic", Font.PLAIN, 18));
            subtitleLabel.setForeground(new Color(232, 240, 255));
            subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            accountLabel.setFont(new Font("Malgun Gothic", Font.BOLD, 18));
            accountLabel.setForeground(Color.WHITE);
            accountLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            pinLabel.setFont(new Font("Malgun Gothic", Font.BOLD, 18));
            pinLabel.setForeground(Color.WHITE);
            pinLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            noteLabel.setFont(new Font("Malgun Gothic", Font.PLAIN, 15));
            noteLabel.setForeground(new Color(220, 231, 255));
            noteLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            cardButton.setAlignmentX(Component.CENTER_ALIGNMENT);
            passbookButton.setAlignmentX(Component.CENTER_ALIGNMENT);
            languageButton.setAlignmentX(Component.CENTER_ALIGNMENT);

            cardButton.addActionListener(e -> startSession(SessionMedium.CARD));
            passbookButton.addActionListener(e -> startSession(SessionMedium.PASSBOOK));
            languageButton.addActionListener(e -> changeLanguage());

            content.add(titleLabel);
            content.add(Box.createVerticalStrut(14));
            content.add(subtitleLabel);
            content.add(Box.createVerticalStrut(24));
            content.add(accountLabel);
            content.add(Box.createVerticalStrut(6));
            content.add(pinLabel);
            content.add(Box.createVerticalStrut(18));
            content.add(noteLabel);
            content.add(Box.createVerticalStrut(28));
            content.add(cardButton);
            content.add(Box.createVerticalStrut(12));
            content.add(passbookButton);
            content.add(Box.createVerticalStrut(12));
            content.add(languageButton);

            add(content, new GridBagConstraints());
            refreshTexts();
        }

        private void refreshTexts() {
            titleLabel.setText(txt("신한은행 ATM 시뮬레이터", "Shinhan Bank ATM Simulator"));
            subtitleLabel.setText(txt("실제 ATM 흐름을 참고한 자바 GUI 과제", "Java GUI assignment based on a real ATM flow"));
            accountLabel.setText(txt("시연 계좌: 000-000-000001", "Demo account: 000-000-000001"));
            pinLabel.setText(txt("시연 비밀번호: 0000", "Demo PIN: 0000"));
            noteLabel.setText(txt("지원 기능: 출금, 입금, 이체, 통장정리, 조회, 언어변경", "Supported: withdrawal, deposit, transfer, passbook, inquiry, language"));
            cardButton.setText(txt("카드로 시작", "Start with Card"));
            passbookButton.setText(txt("통장으로 시작", "Start with Passbook"));
            languageButton.setText(txt("언어 변경", "Change Language"));
        }
    }

    private class PinPanel extends GradientPanel {
        private final JLabel titleLabel = new JLabel("", SwingConstants.CENTER);
        private final JLabel instructionLabel = new JLabel("", SwingConstants.CENTER);
        private final JLabel attemptsLabel = new JLabel("", SwingConstants.CENTER);
        private final JPasswordField pinField = new JPasswordField();
        private final JButton confirmButton = createUtilityButton();
        private final JButton cancelButton = createUtilityButton();
        private final JButton clearButton = createUtilityButton();
        private final JButton backspaceButton = createUtilityButton();

        private PinPanel() {
            setLayout(new BorderLayout(20, 20));
            setBorder(new EmptyBorder(24, 32, 24, 32));

            JPanel topPanel = new JPanel();
            topPanel.setOpaque(false);
            topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

            titleLabel.setFont(new Font("Malgun Gothic", Font.BOLD, 30));
            titleLabel.setForeground(Color.WHITE);
            titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            instructionLabel.setFont(new Font("Malgun Gothic", Font.PLAIN, 18));
            instructionLabel.setForeground(new Color(232, 240, 255));
            instructionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            attemptsLabel.setFont(new Font("Malgun Gothic", Font.PLAIN, 16));
            attemptsLabel.setForeground(new Color(255, 233, 171));
            attemptsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            topPanel.add(titleLabel);
            topPanel.add(Box.createVerticalStrut(10));
            topPanel.add(instructionLabel);
            topPanel.add(Box.createVerticalStrut(10));
            topPanel.add(attemptsLabel);

            pinField.setHorizontalAlignment(JTextField.CENTER);
            pinField.setFont(new Font("Malgun Gothic", Font.BOLD, 28));
            pinField.setEchoChar('●');
            pinField.setEditable(false);

            JPanel centerPanel = new JPanel();
            centerPanel.setOpaque(false);
            centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
            pinField.setMaximumSize(new Dimension(300, 48));
            pinField.setAlignmentX(Component.CENTER_ALIGNMENT);

            centerPanel.add(Box.createVerticalGlue());
            centerPanel.add(pinField);
            centerPanel.add(Box.createVerticalStrut(20));
            centerPanel.add(createKeypad());
            centerPanel.add(Box.createVerticalGlue());

            JPanel bottomPanel = new JPanel(new GridLayout(1, 2, 12, 0));
            bottomPanel.setOpaque(false);
            confirmButton.addActionListener(e -> submitPin());
            cancelButton.addActionListener(e -> resetToWelcome());
            bottomPanel.add(confirmButton);
            bottomPanel.add(cancelButton);

            add(topPanel, BorderLayout.NORTH);
            add(centerPanel, BorderLayout.CENTER);
            add(bottomPanel, BorderLayout.SOUTH);

            refreshTexts();
        }

        private JPanel createKeypad() {
            JPanel keypadWrapper = new JPanel(new GridLayout(0, 3, 10, 10));
            keypadWrapper.setOpaque(false);
            keypadWrapper.setMaximumSize(new Dimension(340, 260));

            for (int number = 1; number <= 9; number++) {
                keypadWrapper.add(createDigitButton(String.valueOf(number)));
            }

            clearButton.addActionListener(e -> clearInput());
            backspaceButton.addActionListener(e -> removeLastDigit());
            keypadWrapper.add(clearButton);
            keypadWrapper.add(createDigitButton("0"));
            keypadWrapper.add(backspaceButton);

            return keypadWrapper;
        }

        private JButton createDigitButton(String digit) {
            JButton button = createUtilityButton();
            button.setText(digit);
            button.setFont(new Font("Malgun Gothic", Font.BOLD, 24));
            button.addActionListener(e -> appendDigit(digit));
            return button;
        }

        private void appendDigit(String digit) {
            String current = new String(pinField.getPassword());
            if (current.length() >= 4) {
                return;
            }
            pinField.setText(current + digit);
        }

        private void removeLastDigit() {
            String current = new String(pinField.getPassword());
            if (current.isEmpty()) {
                return;
            }
            pinField.setText(current.substring(0, current.length() - 1));
        }

        private void clearInput() {
            pinField.setText("");
        }

        private void prepare() {
            clearInput();
            refreshTexts();
            updateAttemptsText();
        }

        private void refreshTexts() {
            titleLabel.setText(sessionMedium == SessionMedium.CARD
                ? txt("카드 비밀번호 입력", "Enter Card PIN")
                : txt("통장 비밀번호 입력", "Enter Passbook PIN"));
            instructionLabel.setText(txt("비밀번호 4자리를 입력하세요.", "Enter your 4-digit PIN."));
            confirmButton.setText(txt("확인", "Confirm"));
            cancelButton.setText(txt("취소", "Cancel"));
            clearButton.setText(txt("전체삭제", "Clear"));
            backspaceButton.setText(txt("한 글자 삭제", "Back"));
            updateAttemptsText();
        }

        private void updateAttemptsText() {
            attemptsLabel.setText(String.format(
                txt("남은 시도 횟수: %d회", "Remaining attempts: %d"),
                5 - pinFailCount
            ));
        }
    }

    private class HomePanel extends GradientPanel {
        private final JLabel brandLabel = new JLabel("", SwingConstants.LEFT);
        private final JLabel statusLabel = new JLabel("", SwingConstants.RIGHT);
        private final JLabel centerTitleLabel = new JLabel("", SwingConstants.CENTER);
        private final JLabel centerInfoLabel = new JLabel("", SwingConstants.CENTER);

        private final JButton withdrawButton = createMainMenuButton();
        private final JButton depositTransferButton = createMainMenuButton();
        private final JButton transferButton = createMainMenuButton();
        private final JButton passbookButton = createMainMenuButton();
        private final JButton simpleServiceButton = createMainMenuButton();

        private final JButton balanceButton = createMainMenuButton();
        private final JButton creditCardButton = createMainMenuButton();
        private final JButton transportButton = createMainMenuButton();
        private final JButton publicPaymentButton = createMainMenuButton();
        private final JButton languageButton = createMainMenuButton();

        private final JButton homeButton = createUtilityButton();
        private final JButton exitButton = createUtilityButton();

        private HomePanel() {
            setLayout(new BorderLayout(16, 16));
            setBorder(new EmptyBorder(18, 18, 18, 18));

            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setOpaque(false);
            brandLabel.setFont(new Font("Malgun Gothic", Font.BOLD, 30));
            brandLabel.setForeground(Color.WHITE);
            statusLabel.setFont(new Font("Malgun Gothic", Font.BOLD, 16));
            statusLabel.setForeground(new Color(232, 240, 255));
            headerPanel.add(brandLabel, BorderLayout.WEST);
            headerPanel.add(statusLabel, BorderLayout.EAST);

            JPanel centerPanel = new JPanel(new BorderLayout(14, 14));
            centerPanel.setOpaque(false);
            centerPanel.add(createButtonColumn(new JButton[] {
                withdrawButton, depositTransferButton, transferButton, passbookButton, simpleServiceButton
            }), BorderLayout.WEST);
            centerPanel.add(createCenterDisplay(), BorderLayout.CENTER);
            centerPanel.add(createButtonColumn(new JButton[] {
                balanceButton, creditCardButton, transportButton, publicPaymentButton, languageButton
            }), BorderLayout.EAST);

            JPanel footerPanel = new JPanel(new GridLayout(1, 2, 12, 0));
            footerPanel.setOpaque(false);
            footerPanel.add(homeButton);
            footerPanel.add(exitButton);

            wireActions();

            add(headerPanel, BorderLayout.NORTH);
            add(centerPanel, BorderLayout.CENTER);
            add(footerPanel, BorderLayout.SOUTH);

            refreshTexts();
        }

        private JPanel createButtonColumn(JButton[] buttons) {
            JPanel panel = new JPanel(new GridLayout(5, 1, 10, 10));
            panel.setOpaque(false);
            panel.setPreferredSize(new Dimension(250, 0));
            for (JButton button : buttons) {
                panel.add(button);
            }
            return panel;
        }

        private JPanel createCenterDisplay() {
            JPanel panel = new JPanel(new BorderLayout(10, 10));
            panel.setBackground(new Color(242, 247, 255));
            panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(134, 160, 205), 2),
                new EmptyBorder(24, 24, 24, 24)
            ));

            centerTitleLabel.setFont(new Font("Malgun Gothic", Font.BOLD, 38));
            centerTitleLabel.setForeground(new Color(24, 70, 144));
            centerInfoLabel.setFont(new Font("Malgun Gothic", Font.PLAIN, 18));
            centerInfoLabel.setForeground(new Color(36, 54, 91));

            panel.add(centerTitleLabel, BorderLayout.CENTER);
            panel.add(centerInfoLabel, BorderLayout.SOUTH);
            return panel;
        }

        private void wireActions() {
            withdrawButton.addActionListener(e -> showWithdrawDialog());
            depositTransferButton.addActionListener(e -> showDepositMenuDialog());
            transferButton.addActionListener(e -> showTransferDialog());
            passbookButton.addActionListener(e -> showPassbookDialog());
            simpleServiceButton.addActionListener(e -> showUnsupportedFeature(
                txt("삼성페이 / 간편결제", "Samsung Pay / Easy Payment"),
                txt(
                    "간편결제 연동은 외부 결제망과 단말기 인증이 필요하므로 이번 과제에서는 화면만 반영했습니다.",
                    "Easy payment integration requires external payment-network authentication, so this assignment keeps only the menu."
                )
            ));

            balanceButton.addActionListener(e -> showBalanceDialog());
            creditCardButton.addActionListener(e -> showUnsupportedFeature(
                txt("신용카드업무", "Credit Card Service"),
                txt(
                    "신용카드 대출/신청 업무는 은행 서버 연동과 추가 인증이 필요해 이번 과제 범위에서 제외했습니다.",
                    "Credit-card services require bank-server integration and extra authentication, so they are excluded from this assignment."
                )
            ));
            transportButton.addActionListener(e -> showUnsupportedFeature(
                txt("전자화폐 / 교통카드", "Electronic Money / Transit Card"),
                txt(
                    "전자화폐와 교통카드 충전은 외부 결제 시스템 연동이 필요하므로 메뉴만 유지했습니다.",
                    "Electronic money and transit-card charging require external payment-system integration, so only the menu is shown."
                )
            ));
            publicPaymentButton.addActionListener(e -> showUnsupportedFeature(
                txt("공과금 / 등록금", "Bills / Tuition"),
                txt(
                    "공과금과 등록금 수납은 기관별 서버 연결이 필요하여 이번 구현에서는 생략했습니다.",
                    "Bill and tuition payments require institution-specific server connections, so they are omitted here."
                )
            ));
            languageButton.addActionListener(e -> changeLanguage());
            homeButton.addActionListener(e -> resetToWelcome());
            exitButton.addActionListener(e -> dispose());
        }

        private void refreshTexts() {
            brandLabel.setText(txt("신한은행", "SHINHAN BANK"));
            statusLabel.setText(
                txt("계좌: ", "Account: ")
                    + account.getAccountNumber()
                    + " | "
                    + txt("매체: ", "Medium: ")
                    + (sessionMedium == SessionMedium.CARD ? txt("카드", "Card") : txt("통장", "Passbook"))
            );

            centerTitleLabel.setText(txt("신한은행 ATM", "Shinhan ATM"));
            centerInfoLabel.setText(
                "<html><div style='text-align:center; line-height:170%;'>"
                    + txt("실제 ATM 흐름을 참고한 과제용 시뮬레이터", "Assignment simulator based on a real ATM flow")
                    + "<br>"
                    + txt("현재 잔액: ", "Current balance: ")
                    + TransactionRecord.formatMoney(account.getBalance(), language)
                    + "<br>"
                    + txt("ATM 보유 현금: ", "ATM cash total: ")
                    + TransactionRecord.formatMoney(cashInventory.getTotalCash(), language)
                    + "<br>"
                    + txt("좌우 메뉴 버튼으로 기능을 선택하세요.", "Choose a function using the side menu buttons.")
                    + "</div></html>"
            );

            withdrawButton.setText(txt("예금출금", "Withdrawal"));
            depositTransferButton.setText(txt("입금/무통장송금", "Deposit/Cash Tx"));
            transferButton.setText(txt("계좌이체", "Transfer"));
            passbookButton.setText(txt("통장정리", "Passbook"));
            simpleServiceButton.setText(txt("삼성페이", "Easy Pay"));

            balanceButton.setText(txt("예금조회", "Inquiry"));
            creditCardButton.setText(txt("신용카드업무", "Card Service"));
            transportButton.setText(txt("전자화폐", "E-Money"));
            publicPaymentButton.setText(txt("공과금/등록금", "Bills/Tuition"));
            languageButton.setText(txt("Foreign Languages", "Foreign Languages"));

            homeButton.setText(txt("처음 화면으로", "Back to Start"));
            exitButton.setText(txt("프로그램 종료", "Exit Program"));
        }
    }

    private static class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D graphics2D = (Graphics2D) graphics.create();
            graphics2D.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            GradientPaint paint = new GradientPaint(
                0,
                0,
                new Color(39, 84, 167),
                getWidth(),
                getHeight(),
                new Color(112, 169, 238)
            );
            graphics2D.setPaint(paint);
            graphics2D.fillRect(0, 0, getWidth(), getHeight());
            graphics2D.dispose();
        }
    }
}
