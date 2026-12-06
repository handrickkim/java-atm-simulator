import java.awt.Component;
import java.awt.Container;
import java.awt.Robot;
import java.awt.Window;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** Optional display-based integration test; use xvfb-run on Linux. */
public class AtmGuiTest {
    private static ShinhanAtmApp app;
    private static int checks;

    private static JButton findButton(Container parent, String text) {
        for (Component component : parent.getComponents()) {
            if (component instanceof JButton button && button.isShowing() && text.equals(button.getText())) return button;
            if (component instanceof Container child) {
                JButton found = findButton(child, text);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static JButton button(String text) {
        JButton found = findButton(app, text);
        if (found == null) throw new AssertionError("Visible button not found: " + text);
        return found;
    }

    private static void visible(String text) throws Exception {
        SwingUtilities.invokeAndWait(() -> button(text));
        checks++;
    }

    private static void click(String text) throws Exception {
        SwingUtilities.invokeAndWait(() -> button(text).doClick(0));
    }

    private static void enterPin(String pin) throws Exception {
        for (char digit : pin.toCharArray()) click(String.valueOf(digit));
    }

    private static void confirmWrongPin() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Timer dismiss = new Timer(100, event -> {
                for (Window window : Window.getWindows()) {
                    if (window instanceof JDialog dialog && dialog.isShowing()) dialog.dispose();
                }
            });
            dismiss.start();
            try { button("확인").doClick(0); }
            finally { dismiss.stop(); }
        });
    }

    private static void capture(String directory, String name) throws Exception {
        if (directory == null) return;
        File output = new File(directory);
        if (!output.isDirectory() && !output.mkdirs()) throw new IllegalStateException("Cannot create screenshot directory");
        Robot robot = new Robot();
        robot.waitForIdle();
        robot.delay(200);
        ImageIO.write(robot.createScreenCapture(app.getBounds()), "png", new File(output, name));
    }

    public static void main(String[] args) throws Exception {
        String output = args.length > 0 ? args[0] : null;
        SwingUtilities.invokeAndWait(() -> {
            app = new ShinhanAtmApp();
            app.setVisible(true);
        });
        try {
            visible("카드로 시작");
            capture(output, "welcome.png");
            click("카드로 시작");
            visible("확인");
            capture(output, "pin.png");
            for (int attempt = 1; attempt <= 5; attempt++) {
                enterPin("1111");
                confirmWrongPin();
                visible(attempt < 5 ? "확인" : "카드로 시작");
            }
            click("통장으로 시작");
            enterPin("0000");
            click("확인");
            visible("예금출금");
            visible("계좌이체");
            capture(output, "main-menu.png");
            click("처음 화면으로");
            visible("통장으로 시작");
            System.out.println("GUI TEST PASSED: " + checks + " checks");
        } finally {
            SwingUtilities.invokeAndWait(app::dispose);
        }
    }
}
