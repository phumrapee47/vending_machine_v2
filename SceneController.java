package projectCG;

import java.awt.*;
import javax.swing.*;

// Main Scene Manager Class
class SceneManager {
    private static JFrame mainFrame;
    private static SceneManager instance;

    private SceneManager() {
        setupFrame();
    }

    public static SceneManager getInstance() {
        if (instance == null) {
            instance = new SceneManager();
        }
        return instance;
    }

    private void setupFrame() {
        mainFrame = new JFrame("TAO BIN - Adventure Game");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(600, 600);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setResizable(false);
    }

    public void switchToScene(JPanel newScene, String title) {
        SwingUtilities.invokeLater(() -> {
            // Stop any timers in the current scene
            if (mainFrame.getContentPane().getComponentCount() > 0) {
                Component currentComponent = mainFrame.getContentPane().getComponent(0);
                if (currentComponent instanceof BeforebornTaobin) {
                    ((BeforebornTaobin) currentComponent).stopAnimation();
                } else if (currentComponent instanceof vendingfallformsky) {
                    ((vendingfallformsky) currentComponent).stopAnimation();
                }
            }

            mainFrame.getContentPane().removeAll();
            mainFrame.setTitle(title);
            mainFrame.add(newScene);
            mainFrame.revalidate();
            mainFrame.repaint();
            mainFrame.setVisible(true);
        });
    }

    public void showFrame() {
        mainFrame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SceneManager manager = SceneManager.getInstance();

            // Start with the first scene
            BeforebornTaobin firstScene = new BeforebornTaobin();
            manager.switchToScene(firstScene, "TAO BIN - Dreamy Adventure Begins");
            manager.showFrame();
        });
    }
}