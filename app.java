import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class app extends opcodes {
    private void loadROM(String filename) {
        try {
            byte[] buffer = Files.readAllBytes(Path.of(filename));
            for (int i = 0; i < buffer.length && START_ADDRESS + i < MEMORY_SIZE; i++) {
                memory[START_ADDRESS + i] = buffer[i] & 0xFF;
            }
        } catch (Exception e) {
            System.out.println("Unable to load ROM: " + filename);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            app emulator = new app();
            emulator.initialize();
            emulator.loadROM("IBM_Logo.ch8");

            JFrame frame = new JFrame("CHIP-8 Emulator");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);

            SwingDisplay screen = new SwingDisplay();
            frame.add(screen);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            screen.requestFocusInWindow();

            final long[] lastTimerTick = {System.nanoTime()};
            new Timer(16, event -> {
                screen.copyKeyStates(emulator.keypad);

                for (int i = 0; i < 11; i++) {
                    emulator.executeCycle();
                }

                screen.setGfx(emulator.gfx);
                screen.repaint();

                long now = System.nanoTime();
                if (now - lastTimerTick[0] >= 16_666_667L) {
                    emulator.tickTimers();
                    lastTimerTick[0] = now;
                }
            }).start();
        });
    }
}
