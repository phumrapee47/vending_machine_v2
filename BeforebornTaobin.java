
package projectCG;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.QuadCurve2D;
import javax.swing.*;
import javax.swing.Timer;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.awt.geom.*;
import java.util.*;
import java.util.List;

class BeforebornTaobin extends JPanel implements ActionListener {
    private Timer timer;

    // Smooth animation variables with floating point precision
    private double carX = -150.0;
    private double carSpeed = 0.0;
    private int roadY = 400;
    private double wheelRotation = 0.0;
    private boolean crashed = false;
    private int crashTimer = 0;
    private double portalSize = 0.0;
    private double portalRotation = 0.0;
    private boolean showPortal = false;
    private int sceneTimer = 0;
    private boolean transitionComplete = false;
    private double time = 0.0;
    private double rayAngle = 0.0;

    // Enhanced animation timing
    private final double TARGET_FPS = 60.0;
    private final int TIMER_DELAY = (int) (1000.0 / TARGET_FPS);
    private long lastFrameTime = System.nanoTime();
    private double deltaTime = 0.0;

    // Flash effect variables
    private boolean isFlashing = false;
    private int flashTimer = 0;
    private double flashIntensity = 0.0;
    private boolean sceneTransitioned = false;

    // Smooth sun and cloud animation variables
    private double sunX = 150.0;
    private double sunY = 70.0;
    private double sunSpeedX = 0.8;
    private double sunSpeedY = 0.3;
    private double sunBobOffset = 0.0;
    private double sunPulse = 0.0;

    // Enhanced cloud positions with smooth movement
    private double cloud1X = 100.0;
    private double cloud1Y = 80.0;
    private double cloud1Speed = 1.2;
    private double cloud1Bob = 0.0;

    private double cloud2X = 400.0;
    private double cloud2Y = 60.0;
    private double cloud2Speed = 0.9;
    private double cloud2Bob = 0.0;

    private double cloud3X = 250.0;
    private double cloud3Y = 100.0;
    private double cloud3Speed = 1.5;
    private double cloud3Bob = 0.0;

    // Smooth vending machine animation
    private int vendingMachineX = 450;
    private int vendingMachineY = 250;
    private boolean vendingMachineHit = false;
    private double machineShakeX = 0.0;
    private double machineShakeY = 0.0;
    private double machineShakeIntensity = 0.0;

    // Enhanced particle systems
    private java.util.List<PortalParticle> portalParticles = new java.util.ArrayList<>();
    private java.util.List<CrashParticle> crashParticles = new java.util.ArrayList<>();
    private java.util.Random random = new java.util.Random();

    // Double buffering for smoother rendering
    private BufferedImage backBuffer;
    private Graphics2D backBufferGraphics;

    // Smooth interpolation helpers
    private double easeInOutQuad(double t) {
        return t < 0.5 ? 2 * t * t : 1 - Math.pow(-2 * t + 2, 2) / 2;
    }

    private double lerp(double a, double b, double t) {
        return a + t * (b - a);
    }

    public BeforebornTaobin() {
        timer = new Timer(TIMER_DELAY, this);
        timer.start();
        setBackground(new Color(135, 206, 235));

        // Initialize double buffering
        setDoubleBuffered(true);

        // Smooth car acceleration
        carSpeed = 2.5;
    }

    public void stopAnimation() {
        if (timer != null) {
            timer.stop();
        }
        if (backBufferGraphics != null) {
            backBufferGraphics.dispose();
        }
    }

    @Override
    public void addNotify() {
        super.addNotify();
        createBackBuffer();
    }

    @Override
    public void removeNotify() {
        super.removeNotify();
        stopAnimation();
    }

    private void createBackBuffer() {
        if (getWidth() > 0 && getHeight() > 0) {
            backBuffer = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
            backBufferGraphics = backBuffer.createGraphics();
            backBufferGraphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            backBufferGraphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            backBufferGraphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        }
    }

    // Helper methods
    public static void drawCurve(Graphics2D g2d, double x1, double y1, double cx, double cy, double x2, double y2) {
        QuadCurve2D curve = new QuadCurve2D.Double(x1, y1, cx, cy, x2, y2);
        g2d.draw(curve);
    }

    public static void drawCircle(Graphics2D g2d, double centerX, double centerY, double radius) {
        double diameter = radius * 2;
        Ellipse2D circle = new Ellipse2D.Double(centerX - radius, centerY - radius, diameter, diameter);
        g2d.draw(circle);
    }

    // Enhanced particle classes
    static class CrashParticle {
        double x, y, vx, vy, life, maxLife;
        Color color;
        double rotation, rotationSpeed;
        double size;

        CrashParticle() {
            maxLife = life = 1.0 + Math.random();
            rotationSpeed = (Math.random() - 0.5) * 10.0;
            size = 2.0 + Math.random() * 4.0;
        }
    }

    static class PortalParticle {
        double x, y, vx, vy, alpha, life;
        Color color;
        double size, rotation;

        PortalParticle() {
            size = 1.0 + Math.random() * 3.0;
            rotation = Math.random() * Math.PI * 2;
        }
    }

    public static void fillCircle(Graphics2D g2d, double centerX, double centerY, double radius, Color color) {
        double diameter = radius * 2;
        Ellipse2D circle = new Ellipse2D.Double(centerX - radius, centerY - radius, diameter, diameter);
        g2d.setColor(color);
        g2d.fill(circle);
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(1.0f));
        g2d.draw(circle);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Create back buffer if needed
        if (backBuffer == null || backBuffer.getWidth() != getWidth() || backBuffer.getHeight() != getHeight()) {
            createBackBuffer();
        }

        if (backBufferGraphics == null)
            return;

        // Clear back buffer
        backBufferGraphics.setColor(getBackground());
        backBufferGraphics.fillRect(0, 0, getWidth(), getHeight());

        // Enhanced rendering hints
        backBufferGraphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        backBufferGraphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        // Draw to back buffer
        drawAnimatedBackground(backBufferGraphics);
        drawRoad(backBufferGraphics);
        drawVendingMachine(backBufferGraphics);

        if (!transitionComplete && !sceneTransitioned) {
            drawCar(backBufferGraphics);
        }

        drawCrashParticles(backBufferGraphics);

        if (showPortal) {
            drawPortal(backBufferGraphics);
            drawPortalParticles(backBufferGraphics);
        }

        if (isFlashing) {
            drawFlashEffect(backBufferGraphics);
        }

        // Draw back buffer to screen
        Graphics2D g2d = (Graphics2D) g;
        g2d.drawImage(backBuffer, 0, 0, null);

        // Handle scene transition
        if (crashed && crashTimer >= 180 && !sceneTransitioned) {
            startFlashTransition();
        }
    }

    public void drawAnimatedBackground(Graphics2D g2d) {
        // Smooth time-based animation
        time += deltaTime * 2.0;
        rayAngle += deltaTime * 45.0; // Degrees per second
        sunPulse = Math.sin(time * 1.5) * 0.3 + 1.0;
        sunBobOffset = Math.sin(time * 0.8) * 8.0;

        // Smooth sun movement with boundary bouncing
        sunX += sunSpeedX * deltaTime * 30.0;
        sunY += sunSpeedY * deltaTime * 30.0 + sunBobOffset * deltaTime * 0.5;

        if (sunX > 550 || sunX < 50) {
            sunSpeedX = -sunSpeedX;
            sunX = Math.max(50, Math.min(550, sunX));
        }
        if (sunY > 120 || sunY < 30) {
            sunSpeedY = -sunSpeedY;
            sunY = Math.max(30, Math.min(120, sunY));
        }

        // Smooth cloud movement
        cloud1X += cloud1Speed * deltaTime * 30.0;
        cloud1Bob = Math.sin(time * 0.6 + 0.0) * 4.0;

        cloud2X += cloud2Speed * deltaTime * 30.0;
        cloud2Bob = Math.sin(time * 0.8 + 2.0) * 3.5;

        cloud3X += cloud3Speed * deltaTime * 30.0;
        cloud3Bob = Math.sin(time * 0.7 + 4.0) * 5.0;

        // Reset cloud positions smoothly
        if (cloud1X > 650) {
            cloud1X = -150;
            cloud1Y = 60 + random.nextDouble() * 60;
        }
        if (cloud2X > 650) {
            cloud2X = -120;
            cloud2Y = 40 + random.nextDouble() * 80;
        }
        if (cloud3X > 650) {
            cloud3X = -100;
            cloud3Y = 80 + random.nextDouble() * 40;
        }

        // Draw clouds and sun
        drawAnimatedCloud(g2d, cloud1X, cloud1Y + cloud1Bob, 1.0, time);
        drawAnimatedCloud(g2d, cloud2X, cloud2Y + cloud2Bob, 0.8, time + 1.0);
        drawAnimatedCloud(g2d, cloud3X, cloud3Y + cloud3Bob, 1.2, time + 0.5);
        drawAnimatedSun(g2d, (int) sunX, (int) (sunY + sunBobOffset), (int) (40 * sunPulse));
    }

    public void drawAnimatedCloud(Graphics2D g2d, double x, double y, double scale, double animTime) {
        double bobY = y + Math.sin(animTime * 0.5 + x * 0.01) * 2 * scale;

        // Cloud shadow
        g2d.setColor(new Color(180, 180, 180, 80));
        drawCloudShape(g2d, x + 3, bobY + 3, scale);

        // Main cloud
        g2d.setColor(Color.WHITE);
        drawCloudShape(g2d, x, bobY, scale);
    }

    private void drawCloudShape(Graphics2D g2d, double x, double y, double scale) {
        int baseRadius = (int) (25 * scale);
        fillCircle(g2d, x, y, baseRadius, g2d.getColor());
        fillCircle(g2d, x + 20 * scale, y - 5 * scale, (int) (30 * scale), g2d.getColor());
        fillCircle(g2d, x + 45 * scale, y, baseRadius, g2d.getColor());
        fillCircle(g2d, x + 15 * scale, y + 15 * scale, (int) (20 * scale), g2d.getColor());
        fillCircle(g2d, x + 35 * scale, y + 12 * scale, (int) (18 * scale), g2d.getColor());
    }

    private void drawAnimatedSun(Graphics2D g2d, int centerX, int centerY, int radius) {
        // Sun rays
        int rayCount = 24;
        double baseRayLength = radius + 20;
        double pulseEffect = 1.0 + 0.4 * Math.sin(time * 3.0);
        double rayLength = baseRayLength * pulseEffect;

        g2d.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        for (int i = 0; i < rayCount; i++) {
            double angle = Math.toRadians(rayAngle + (360.0 / rayCount) * i);
            double innerRadius = radius * 0.9;
            int x1 = (int) (centerX + Math.cos(angle) * innerRadius);
            int y1 = (int) (centerY + Math.sin(angle) * innerRadius);
            int x2 = (int) (centerX + Math.cos(angle) * rayLength);
            int y2 = (int) (centerY + Math.sin(angle) * rayLength);

            double intensity = 0.7 + 0.3 * Math.sin(time * 2.0 + i * 0.5);
            Color rayColor = new Color(255, (int) (215 * intensity), (int) (50 * intensity), (int) (200 * intensity));
            g2d.setColor(rayColor);
            g2d.drawLine(x1, y1, x2, y2);
        }

        // Sun body
        g2d.setColor(new Color(255, 255, 0));
        g2d.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);

        // Sun face
        if (radius > 25) {
            g2d.setColor(new Color(255, 180, 0));
            double eyeSize = radius * 0.15;
            double eyeOffset = radius * 0.25;

            // Eyes
            g2d.fillOval((int) (centerX - eyeOffset), (int) (centerY - eyeSize), (int) eyeSize, (int) eyeSize);
            g2d.fillOval((int) (centerX + eyeOffset - eyeSize), (int) (centerY - eyeSize), (int) eyeSize,
                    (int) eyeSize);

            // Smile
            g2d.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            double smileWidth = radius * 0.6;
            double smileHeight = radius * 0.4;
            g2d.drawArc((int) (centerX - smileWidth / 2), (int) (centerY - smileHeight / 4),
                    (int) smileWidth, (int) smileHeight, 0, -180);
        }
    }

    public void drawRoad(Graphics2D g2d) {
        // Road with gradient
        GradientPaint roadGradient = new GradientPaint(0, roadY, new Color(80, 80, 80), 0, roadY + 200,
                new Color(45, 45, 45));
        g2d.setPaint(roadGradient);
        g2d.fillRect(0, roadY, 600, 200);

        // Road markings
        g2d.setColor(new Color(255, 255, 255, 200));
        double dashOffset = crashed ? 0 : (sceneTimer * deltaTime * 100.0) % 30;
        g2d.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[] { 20, 10 },
                (float) dashOffset));
        g2d.drawLine(0, roadY + 100, 600, roadY + 100);

        // Road edges
        g2d.setColor(new Color(255, 255, 0));
        g2d.setStroke(new BasicStroke(3f));
        g2d.drawLine(0, roadY, 600, roadY);
        g2d.drawLine(0, roadY + 200, 600, roadY + 200);
    }

    public void drawVendingMachine(Graphics2D g2d) {
        double shakeX = vendingMachineX + machineShakeX;
        double shakeY = vendingMachineY + machineShakeY;

        // Vending machine body
        g2d.setColor(new Color(220, 60, 60));
        g2d.fillRoundRect((int) shakeX, (int) shakeY, 80, 150, 10, 10);

        // Machine outline
        g2d.setColor(new Color(100, 20, 20));
        g2d.setStroke(new BasicStroke(3f));
        g2d.drawRoundRect((int) shakeX, (int) shakeY, 80, 150, 10, 10);

        // Screen
        g2d.setColor(new Color(70, 70, 120));
        g2d.fillRoundRect((int) shakeX + 10, (int) shakeY + 20, 60, 40, 5, 5);

        // Selection buttons
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 2; j++) {
                g2d.setColor(Color.LIGHT_GRAY);
                g2d.fillRoundRect((int) shakeX + 15 + j * 25, (int) shakeY + 70 + i * 20, 20, 15, 2, 2);
            }
        }

        // Dispense area
        g2d.setColor(new Color(120, 120, 120));
        g2d.fillRoundRect((int) shakeX + 5, (int) shakeY + 130, 70, 15, 5, 5);

        // Crack effect when hit
        if (vendingMachineHit) {
            g2d.setColor(new Color(0, 0, 0, 180));
            g2d.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.drawLine((int) shakeX + 10, (int) shakeY + 30, (int) shakeX + 40, (int) shakeY + 60);
            g2d.drawLine((int) shakeX + 40, (int) shakeY + 60, (int) shakeX + 70, (int) shakeY + 40);
            g2d.drawLine((int) shakeX + 30, (int) shakeY + 80, (int) shakeX + 50, (int) shakeY + 120);
        }
    }

    public void drawCar(Graphics2D g2d) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setStroke(new BasicStroke(2));

        double baseX = carX;
        double baseY = roadY - 45;

        if (crashed && machineShakeIntensity > 0) {
            baseX += (random.nextDouble() - 0.5) * machineShakeIntensity;
            baseY += (random.nextDouble() - 0.5) * machineShakeIntensity * 0.5;
        }

        // Car shadow
        g2d.setColor(new Color(0, 0, 0, 60));
        g2d.fillOval((int) baseX + 5, (int) baseY + 45, 160, 18);

        // Car body
        Color carColor = crashed ? new Color(140, 140, 140) : new Color(30, 144, 255);
        g2d.setColor(carColor);

        // Main body
        g2d.fillRoundRect((int) baseX + 10, (int) baseY, 145, 40, 25, 25);

        // Roof (if not crashed)
        if (!crashed) {
            g2d.fillArc((int) baseX + 40, (int) baseY - 15, 80, 25, 0, 180);
        }

        // Windows
        if (!crashed) {
            g2d.setColor(new Color(100, 150, 200, 180));
            g2d.fillArc((int) baseX + 45, (int) baseY - 12, 70, 20, 0, 180);
        }

        // Headlights
        g2d.setColor(Color.WHITE);
        g2d.fillOval((int) baseX + 5, (int) baseY + 10, 15, 20);

        // Taillights
        g2d.setColor(Color.RED);
        g2d.fillOval((int) baseX + 145, (int) baseY + 10, 15, 20);

        // Wheels
        drawWheel(g2d, (int) baseX + 35, (int) baseY + 42, 18, !crashed);
        drawWheel(g2d, (int) baseX + 125, (int) baseY + 42, 18, !crashed);
    }

    private void drawWheel(Graphics2D g2d, int cx, int cy, int r, boolean working) {
        // Tire
        g2d.setColor(working ? new Color(60, 60, 60) : new Color(30, 30, 30));
        g2d.fillOval(cx - r, cy - r, r * 2, r * 2);

        // Rim
        g2d.setColor(working ? new Color(140, 140, 140) : new Color(80, 80, 80));
        g2d.fillOval(cx - r + 6, cy - r + 6, (r - 6) * 2, (r - 6) * 2);

        // Spokes
        if (working) {
            g2d.setStroke(new BasicStroke(2f));
            for (int i = 0; i < 5; i++) {
                double angle = i * Math.PI * 2 / 5 + wheelRotation;
                int x1 = cx + (int) ((r - 10) * Math.cos(angle));
                int y1 = cy + (int) ((r - 10) * Math.sin(angle));
                g2d.drawLine(cx, cy, x1, y1);
            }
        }

        // Center cap
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.fillOval(cx - 4, cy - 4, 8, 8);
    }

    public void drawPortal(Graphics2D g2d) {
        double portalCenterX = vendingMachineX + 40;
        double portalCenterY = vendingMachineY + 75;

        // Portal rings
        g2d.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        for (int layer = 0; layer < 6; layer++) {
            double alpha = 1.0 - (layer * 0.12);
            double currentSize = portalSize - (layer * 15);
            if (currentSize > 0) {
                Color portalColor = new Color(
                        (int) (80 + layer * 25 + Math.sin(time + layer) * 20),
                        (int) (30 + layer * 35 + Math.cos(time + layer * 0.7) * 15),
                        (int) (180 + layer * 15 + Math.sin(time * 1.3 + layer) * 25),
                        (int) (255 * alpha));
                g2d.setColor(portalColor);

                int spikeCount = 12 + layer * 2;
                double ringRadius = currentSize / 2;

                for (int j = 0; j < spikeCount; j++) {
                    double angle = portalRotation * (1.0 + layer * 0.2) + (j * 2 * Math.PI / spikeCount);
                    double innerRadius = ringRadius - 12 - layer * 2;
                    double outerRadius = ringRadius + (Math.sin(time * 2 + j * 0.5) * 8);

                    int x1 = (int) (portalCenterX + innerRadius * Math.cos(angle));
                    int y1 = (int) (portalCenterY + innerRadius * Math.sin(angle));
                    int x2 = (int) (portalCenterX + outerRadius * Math.cos(angle));
                    int y2 = (int) (portalCenterY + outerRadius * Math.sin(angle));

                    g2d.drawLine(x1, y1, x2, y2);
                }
            }
        }

        // Portal center
        if (portalSize > 40) {
            double coreRadius = portalSize / 3.5;
            g2d.setColor(new Color(255, 255, 255, 220));
            g2d.fillOval((int) (portalCenterX - coreRadius), (int) (portalCenterY - coreRadius),
                    (int) (coreRadius * 2), (int) (coreRadius * 2));
        }
    }

    public void drawPortalParticles(Graphics2D g2d) {
        for (PortalParticle particle : portalParticles) {
            if (particle.alpha > 0) {
                g2d.setColor(new Color(particle.color.getRed(), particle.color.getGreen(), particle.color.getBlue(),
                        (int) (255 * particle.alpha)));
                g2d.fillOval((int) (particle.x - particle.size), (int) (particle.y - particle.size),
                        (int) (particle.size * 2), (int) (particle.size * 2));
            }
        }
    }

    public void drawCrashParticles(Graphics2D g2d) {
        for (CrashParticle particle : crashParticles) {
            if (particle.life > 0) {
                double alpha = particle.life / particle.maxLife;
                g2d.setColor(new Color(particle.color.getRed(), particle.color.getGreen(), particle.color.getBlue(),
                        (int) (255 * alpha)));

                // Rotated square particle
                AffineTransform oldTransform = g2d.getTransform();
                g2d.translate(particle.x, particle.y);
                g2d.rotate(particle.rotation);
                g2d.fillRect((int) (-particle.size / 2), (int) (-particle.size / 2), (int) particle.size,
                        (int) particle.size);
                g2d.setTransform(oldTransform);
            }
        }
    }

    private void startFlashTransition() {
        if (!isFlashing) {
            isFlashing = true;
            flashTimer = 0;
            flashIntensity = 0.0;
        }
    }

    private void drawFlashEffect(Graphics2D g2d) {
        if (flashTimer < 30) {
            double progress = flashTimer / 30.0;
            flashIntensity = easeInOutQuad(progress) * 255;
        } else if (flashTimer < 60) {
            flashIntensity = 255;
        } else if (flashTimer < 90) {
            double progress = (90 - flashTimer) / 30.0;
            flashIntensity = easeInOutQuad(progress) * 255;
        } else {
            isFlashing = false;
            sceneTransitioned = true;
            transitionToVendingMachine();
            return;
        }

        // Flash overlay
        g2d.setColor(new Color(255, 255, 255, (int) flashIntensity));
        g2d.fillRect(0, 0, getWidth(), getHeight());
        flashTimer++;
    }

    private void transitionToVendingMachine() {
        try {
            vendingfallformsky nextScene = new vendingfallformsky();
            SceneManager.getInstance().switchToScene(nextScene, "Cinematic Vending Machine Fall");
        } catch (Exception e) {
            System.out.println("Could not transition to next scene: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // Calculate smooth delta time
        long currentTime = System.nanoTime();
        deltaTime = (currentTime - lastFrameTime) / 1_000_000_000.0;
        lastFrameTime = currentTime;
        deltaTime = Math.min(deltaTime, 1.0 / 30.0);

        sceneTimer++;

        if (!crashed) {
            carX += carSpeed * deltaTime * 60.0;
            wheelRotation += deltaTime * 5.0;

            // Check collision
            if (carX + 120 >= vendingMachineX - 5 && carX <= vendingMachineX + 85 && !crashed) {
                crashed = true;
                vendingMachineHit = true;
                crashTimer = 0;
                machineShakeIntensity = 15.0;

                // Create crash particles
                for (int i = 0; i < 25; i++) {
                    CrashParticle particle = new CrashParticle();
                    particle.x = carX + 60 + (random.nextDouble() - 0.5) * 80;
                    particle.y = roadY - 20 + (random.nextDouble() - 0.5) * 50;
                    particle.vx = (random.nextDouble() - 0.5) * 15;
                    particle.vy = (random.nextDouble() - 0.5) * 12 - 5;
                    particle.color = new Color(180 + random.nextInt(75), random.nextInt(120), random.nextInt(60));
                    particle.life = 1.0 + random.nextDouble();
                    particle.maxLife = particle.life;
                    particle.rotation = random.nextDouble() * Math.PI * 2;
                    particle.rotationSpeed = (random.nextDouble() - 0.5) * 8.0;
                    crashParticles.add(particle);
                }
            }
        } else {
            crashTimer++;

            // Machine shake decay
            if (crashTimer < 60) {
                double shakeDecay = (60.0 - crashTimer) / 60.0;
                machineShakeX = (random.nextDouble() - 0.5) * machineShakeIntensity * shakeDecay;
                machineShakeY = (random.nextDouble() - 0.5) * machineShakeIntensity * shakeDecay * 0.5;
            } else {
                machineShakeX = lerp(machineShakeX, 0, deltaTime * 5.0);
                machineShakeY = lerp(machineShakeY, 0, deltaTime * 5.0);
                machineShakeIntensity *= 0.95;
            }

            // Portal effect
            if (crashTimer > 120 && !showPortal) {
                showPortal = true;
                portalSize = 0;
            }

            if (showPortal) {
                portalSize += deltaTime * 80.0;
                portalRotation += deltaTime * 2.0;

                // Create portal particles
                if (portalSize > 50 && random.nextDouble() < 0.3 * deltaTime * 60.0) {
                    PortalParticle particle = new PortalParticle();
                    double angle = random.nextDouble() * 2 * Math.PI;
                    double distance = random.nextDouble() * portalSize * 0.8;
                    particle.x = vendingMachineX + 40 + distance * Math.cos(angle);
                    particle.y = vendingMachineY + 75 + distance * Math.sin(angle);
                    particle.vx = -Math.cos(angle) * (2 + random.nextDouble() * 3);
                    particle.vy = -Math.sin(angle) * (2 + random.nextDouble() * 3);
                    particle.color = new Color(80 + random.nextInt(120), 30 + random.nextInt(170),
                            180 + random.nextInt(75));
                    particle.alpha = 1.0;
                    particle.life = 1.0 + random.nextDouble() * 2.0;
                    portalParticles.add(particle);
                }
            }
        }

        // Update particles
        crashParticles.removeIf(p -> p.life <= 0);
        for (CrashParticle particle : crashParticles) {
            particle.x += particle.vx * deltaTime * 60.0;
            particle.y += particle.vy * deltaTime * 60.0;
            particle.vy += 400.0 * deltaTime; // Gravity
            particle.vx *= Math.pow(0.98, deltaTime * 60.0); // Air resistance
            particle.life -= deltaTime * 0.8;
            particle.rotation += particle.rotationSpeed * deltaTime;
        }

        portalParticles.removeIf(p -> p.alpha <= 0);
        for (PortalParticle particle : portalParticles) {
            particle.x += particle.vx * deltaTime * 60.0;
            particle.y += particle.vy * deltaTime * 60.0;
            particle.alpha -= deltaTime * 0.8;
            particle.rotation += deltaTime * 2.0;

            // Spiral motion towards center
            double centerX = vendingMachineX + 40;
            double centerY = vendingMachineY + 75;
            double dx = centerX - particle.x;
            double dy = centerY - particle.y;
            particle.vx += dx * deltaTime * 2.0;
            particle.vy += dy * deltaTime * 2.0;
        }

        repaint();
    }
}
