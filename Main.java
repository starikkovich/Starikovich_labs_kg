import javax.swing.*;
import javax.swing.event.ChangeEvent;
import java.awt.*;
import java.awt.datatransfer.StringSelection;

public class Main extends JFrame {
    private boolean updating = false;
    private final JSlider[] rgbSliders = new JSlider[3];
    private final JTextField[] rgbFields = new JTextField[3];
    private final JSlider[] cmykSliders = new JSlider[4];
    private final JTextField[] cmykFields = new JTextField[4];
    private final JSlider[] hslSliders = new JSlider[3];
    private final JTextField[] hslFields = new JTextField[3];
    private final JPanel colorPreview;
    private final JTextField hexField;

    public Main() {
        setTitle("Color Converter");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new GridLayout(3, 1));
        mainPanel.add(createRGBPanel());
        mainPanel.add(createCMYKPanel());
        mainPanel.add(createHSLPanel());
        add(mainPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        hexField = new JTextField(10);
        hexField.setEditable(false);
        JButton copyBtn = new JButton("Copy HEX");
        JButton randomBtn = new JButton("Random color");
        JButton chooseBtn = new JButton("Choose color");

        colorPreview = new JPanel();
        colorPreview.setPreferredSize(new Dimension(100, 50));

        copyBtn.addActionListener(e -> {
            Toolkit.getDefaultToolkit().getSystemClipboard()
                    .setContents(new StringSelection(hexField.getText()), null);
            JOptionPane.showMessageDialog(this, "HEX скопирован!");
        });

        randomBtn.addActionListener(e -> setColor(new Color(
                (float) Math.random(),
                (float) Math.random(),
                (float) Math.random()
        )));

        chooseBtn.addActionListener(e -> {
            Color c = JColorChooser.showDialog(this, "Выберите цвет", getCurrentColor());
            if (c != null) setColor(c);
        });

        bottomPanel.add(new JLabel("HEX:"));
        bottomPanel.add(hexField);
        bottomPanel.add(copyBtn);
        bottomPanel.add(randomBtn);
        bottomPanel.add(chooseBtn);
        bottomPanel.add(colorPreview);
        add(bottomPanel, BorderLayout.SOUTH);

        setColor(Color.RED);
        pack();
        setVisible(true);
    }

    private JPanel createRGBPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 3));
        panel.setBorder(BorderFactory.createTitledBorder("RGB Model"));
        String[] labels = {"R", "G", "B"};
        for (int i = 0; i < 3; i++) {
            rgbSliders[i] = createSlider(0, 255);
            rgbFields[i] = new JTextField(4);
            int index = i;

            rgbSliders[i].addChangeListener(e -> {
                if (!rgbSliders[index].getValueIsAdjusting()) updateFromRGB();
            });
            rgbFields[i].addActionListener(e -> {
                try {
                    int val = Integer.parseInt(rgbFields[index].getText());
                    rgbSliders[index].setValue(Math.max(0, Math.min(255, val)));
                    updateFromRGB();
                } catch (NumberFormatException ignored) {}
            });

            panel.add(new JLabel(labels[i]));
            panel.add(rgbSliders[i]);
            panel.add(rgbFields[i]);
        }
        return panel;
    }

    private JPanel createCMYKPanel() {
        JPanel panel = new JPanel(new GridLayout(4, 3));
        panel.setBorder(BorderFactory.createTitledBorder("CMYK Model"));
        String[] labels = {"C", "M", "Y", "K"};
        for (int i = 0; i < 4; i++) {
            cmykSliders[i] = createSlider(0, 100);
            cmykFields[i] = new JTextField(4);
            int index = i;

            cmykSliders[i].addChangeListener(e -> {
                if (!cmykSliders[index].getValueIsAdjusting()) updateFromCMYK();
            });
            cmykFields[i].addActionListener(e -> {
                try {
                    int val = Integer.parseInt(cmykFields[index].getText());
                    cmykSliders[index].setValue(Math.max(0, Math.min(100, val)));
                    updateFromCMYK();
                } catch (NumberFormatException ignored) {}
            });

            panel.add(new JLabel(labels[i]));
            panel.add(cmykSliders[i]);
            panel.add(cmykFields[i]);
        }
        return panel;
    }

    private JPanel createHSLPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 3));
        panel.setBorder(BorderFactory.createTitledBorder("HSL Model"));
        String[] labels = {"H", "S", "L"};
        int[] max = {360, 100, 100};
        for (int i = 0; i < 3; i++) {
            hslSliders[i] = createSlider(0, max[i]);
            hslFields[i] = new JTextField(4);
            int index = i;

            hslSliders[i].addChangeListener(e -> {
                if (!hslSliders[index].getValueIsAdjusting()) updateFromHSL();
            });
            hslFields[i].addActionListener(e -> {
                try {
                    int val = Integer.parseInt(hslFields[index].getText());
                    hslSliders[index].setValue(Math.max(0, Math.min(max[index], val)));
                    updateFromHSL();
                } catch (NumberFormatException ignored) {}
            });

            panel.add(new JLabel(labels[i]));
            panel.add(hslSliders[i]);
            panel.add(hslFields[i]);
        }
        return panel;
    }

    private JSlider createSlider(int min, int max) {
        JSlider s = new JSlider(min, max);
        s.setMajorTickSpacing((max - min) / 5);
        s.setMinorTickSpacing((max - min) / 10);
        s.setPaintTicks(true);
        s.setPaintLabels(true);
        return s;
    }

    private void updateFromRGB() {
        if (updating) return;
        updating = true;
        int r = rgbSliders[0].getValue();
        int g = rgbSliders[1].getValue();
        int b = rgbSliders[2].getValue();
        setColor(new Color(r, g, b));
        updating = false;
    }

    private void updateFromCMYK() {
        if (updating) return;
        updating = true;
        double c = cmykSliders[0].getValue() / 100.0;
        double m = cmykSliders[1].getValue() / 100.0;
        double y = cmykSliders[2].getValue() / 100.0;
        double k = cmykSliders[3].getValue() / 100.0;
        int r = (int) (255 * (1 - c) * (1 - k));
        int g = (int) (255 * (1 - m) * (1 - k));
        int b = (int) (255 * (1 - y) * (1 - k));
        setColor(new Color(r, g, b));
        updating = false;
    }

    private void updateFromHSL() {
        if (updating) return;
        updating = true;
        float h = hslSliders[0].getValue();
        float s = hslSliders[1].getValue() / 100f;
        float l = hslSliders[2].getValue() / 100f;
        setColor(hslToRgb(h, s, l));
        updating = false;
    }

    private void setColor(Color c) {
        // обновляем все модели
        int r = c.getRed(), g = c.getGreen(), b = c.getBlue();

        // RGB
        for (int i = 0; i < 3; i++) {
            int val = (i == 0 ? r : i == 1 ? g : b);
            rgbSliders[i].setValue(val);
            rgbFields[i].setText(String.valueOf(val));
        }

        // CMYK
        double rd = r / 255.0, gd = g / 255.0, bd = b / 255.0;
        double k = 1 - Math.max(rd, Math.max(gd, bd));
        double cmykC = (1 - rd - k) / (1 - k + 1e-9);
        double cmykM = (1 - gd - k) / (1 - k + 1e-9);
        double cmykY = (1 - bd - k) / (1 - k + 1e-9);
        double[] cmyk = {cmykC, cmykM, cmykY, k};
        for (int i = 0; i < 4; i++) {
            int val = (int) Math.round(cmyk[i] * 100);
            cmykSliders[i].setValue(val);
            cmykFields[i].setText(String.valueOf(val));
        }

        // HSL
        float[] hsl = rgbToHsl(c);
        hslSliders[0].setValue((int) hsl[0]);
        hslSliders[1].setValue((int) (hsl[1] * 100));
        hslSliders[2].setValue((int) (hsl[2] * 100));
        hslFields[0].setText(String.valueOf((int) hsl[0]));
        hslFields[1].setText(String.valueOf((int) (hsl[1] * 100)));
        hslFields[2].setText(String.valueOf((int) (hsl[2] * 100)));

        // HEX и превью
        hexField.setText(String.format("#%02X%02X%02X", r, g, b));
        colorPreview.setBackground(c);
    }

    private Color getCurrentColor() {
        return new Color(rgbSliders[0].getValue(), rgbSliders[1].getValue(), rgbSliders[2].getValue());
    }

    private static float[] rgbToHsl(Color color) {
        float r = color.getRed() / 255f;
        float g = color.getGreen() / 255f;
        float b = color.getBlue() / 255f;
        float max = Math.max(r, Math.max(g, b));
        float min = Math.min(r, Math.min(g, b));
        float h, s, l;
        l = (max + min) / 2;
        if (max == min) {
            h = s = 0;
        } else {
            float d = max - min;
            s = l > 0.5 ? d / (2 - max - min) : d / (max + min);
            if (max == r) h = (g - b) / d + (g < b ? 6 : 0);
            else if (max == g) h = (b - r) / d + 2;
            else h = (r - g) / d + 4;
            h *= 60;
        }
        return new float[]{h, s, l};
    }

    private static Color hslToRgb(float h, float s, float l) {
        float c = (1 - Math.abs(2 * l - 1)) * s;
        float x = c * (1 - Math.abs((h / 60) % 2 - 1));
        float m = l - c / 2;
        float r = 0, g = 0, b = 0;
        if (h < 60) { r = c; g = x; }
        else if (h < 120) { r = x; g = c; }
        else if (h < 180) { g = c; b = x; }
        else if (h < 240) { g = x; b = c; }
        else if (h < 300) { r = x; b = c; }
        else { r = c; b = x; }
        return new Color(
                Math.round((r + m) * 255),
                Math.round((g + m) * 255),
                Math.round((b + m) * 255)
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
    }
}
