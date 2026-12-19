import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class SwingDisplay extends JPanel {
    private static final int VIDEO_WIDTH = 64;
    private static final int VIDEO_HEIGHT = 32;
    private static final int SCALE = 12;

    private final boolean[] display = new boolean[VIDEO_WIDTH * VIDEO_HEIGHT];
    private final boolean[] keypad = new boolean[16];

    public SwingDisplay() {
        setPreferredSize(new Dimension(VIDEO_WIDTH * SCALE, VIDEO_HEIGHT * SCALE));
        setBackground(Color.BLACK);
        setFocusable(true);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent event) {
                int key = getChip8Key(event.getKeyCode());
                if (key >= 0) {
                    keypad[key] = true;
                }
            }

            @Override
            public void keyReleased(KeyEvent event) {
                int key = getChip8Key(event.getKeyCode());
                if (key >= 0) {
                    keypad[key] = false;
                }
            }
        });
    }

    private int getChip8Key(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_X: return 0x0;
            case KeyEvent.VK_1: return 0x1;
            case KeyEvent.VK_2: return 0x2;
            case KeyEvent.VK_3: return 0x3;
            case KeyEvent.VK_Q: return 0x4;
            case KeyEvent.VK_W: return 0x5;
            case KeyEvent.VK_E: return 0x6;
            case KeyEvent.VK_A: return 0x7;
            case KeyEvent.VK_S: return 0x8;
            case KeyEvent.VK_D: return 0x9;
            case KeyEvent.VK_Z: return 0xA;
            case KeyEvent.VK_C: return 0xB;
            case KeyEvent.VK_4: return 0xC;
            case KeyEvent.VK_R: return 0xD;
            case KeyEvent.VK_F: return 0xE;
            case KeyEvent.VK_V: return 0xF;
            default: return -1;
        }
    }

    public void setGfx(boolean[] gfx) {
        if (gfx.length == display.length) {
            System.arraycopy(gfx, 0, display, 0, display.length);
        }
    }

    public void copyKeyStates(boolean[] target) {
        for (int i = 0; i < keypad.length; i++) {
            target[i] = keypad[i];
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.WHITE);

        for (int y = 0; y < VIDEO_HEIGHT; y++) {
            for (int x = 0; x < VIDEO_WIDTH; x++) {
                if (display[y * VIDEO_WIDTH + x]) {
                    g.fillRect(x * SCALE, y * SCALE, SCALE, SCALE);
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("CHIP-8 Swing Test");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            SwingDisplay screen = new SwingDisplay();
            frame.add(screen);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            screen.requestFocusInWindow();
        });
    }
}
