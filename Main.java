import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.FontMetrics;
import java.awt.BasicStroke;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.TreeSet;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;

/**
 * Group 9 - SSTF Disk Scheduling
 * Main class: handles the GUI, input validation, and result display.
 */
public class Main extends JFrame {

    private JTextField diskSizeField;
    private JTextField headField;
    private JTextField requestCountField;

    private DefaultTableModel requestModel;
    private DefaultTableModel resultModel;

    private JTable requestTable;
    private JTable resultTable;

    private JLabel sequenceLabel;
    private JLabel totalLabel;
    private JLabel averageLabel;

    private DiskGraphPanel graphPanel;
    private JPanel resultsPanel;

    public Main() {
        setTitle("Group 9 - SSTF Disk Scheduling");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 780);
        setMinimumSize(new Dimension(850, 650));
        setLocationRelativeTo(null);

        JPanel page = new JPanel();
        page.setBackground(new Color(245, 247, 250));
        page.setBorder(new EmptyBorder(20, 24, 20, 24));
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("Group 9 | Disk Scheduling (SSTF)");
        heading.setFont(new Font("Arial", Font.BOLD, 22));
        heading.setAlignmentX(CENTER_ALIGNMENT);
        page.add(heading);
        page.add(Box.createVerticalStrut(16));

        page.add(createInputPanel());
        page.add(Box.createVerticalStrut(12));
        page.add(createRequestPanel());
        page.add(Box.createVerticalStrut(12));

        resultsPanel = createResultsPanel();
        resultsPanel.setVisible(false);
        page.add(resultsPanel);

        JScrollPane pageScroll = new JScrollPane(page);
        pageScroll.setBorder(null);
        pageScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(pageScroll);

        // Start with four empty request rows.
        requestCountField.setText("4");
        generateRequestTable();
    }

    // Creates the disk size, head position, and request count inputs.
    private JPanel createInputPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 224, 230)),
                new EmptyBorder(16, 16, 16, 16)));

        JPanel fields = new JPanel(new java.awt.GridLayout(1, 3, 12, 0));
        fields.setBackground(Color.WHITE);

        diskSizeField = new JTextField("200");
        headField = new JTextField("50");
        requestCountField = new JTextField("4");

        fields.add(createField("Disk Size", diskSizeField));
        fields.add(createField("Initial Head Position", headField));
        fields.add(createField("Number of Requests", requestCountField));

        JButton generateButton = new JButton("Generate Request Table");
        generateButton.addActionListener(e -> generateRequestTable());

        JPanel buttonRow = new JPanel(new BorderLayout());
        buttonRow.setBackground(Color.WHITE);
        buttonRow.add(generateButton, BorderLayout.EAST);

        panel.add(fields, BorderLayout.CENTER);
        panel.add(buttonRow, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createField(String labelText, JTextField field) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setBackground(Color.WHITE);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.BOLD, 13));

        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    // Creates the editable request table and its buttons.
    private JPanel createRequestPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 224, 230)),
                new EmptyBorder(16, 16, 16, 16)));

        JLabel title = new JLabel("Disk Request Queue");
        title.setFont(new Font("Arial", Font.BOLD, 17));

        requestModel = new DefaultTableModel(
                new Object[]{"Request #", "Cylinder Number"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 1;
            }
        };

        requestTable = new JTable(requestModel);
        requestTable.setRowHeight(28);
        requestTable.getTableHeader().setReorderingAllowed(false);

        JPanel buttonRow = new JPanel(new BorderLayout());
        buttonRow.setBackground(Color.WHITE);

        JPanel leftButtons = new JPanel();
        leftButtons.setBackground(Color.WHITE);

        JButton sampleButton = new JButton("Load Sample Data");
        sampleButton.addActionListener(e -> loadSampleData());

        JButton resetButton = new JButton("Reset / Clear");
        resetButton.addActionListener(e -> resetAll());

        leftButtons.add(sampleButton);
        leftButtons.add(resetButton);

        JButton solveButton = new JButton("Solve SSTF");
        solveButton.setBackground(new Color(25, 135, 84));
        solveButton.setForeground(Color.WHITE);
        solveButton.addActionListener(e -> calculateSSTF());

        buttonRow.add(leftButtons, BorderLayout.WEST);
        buttonRow.add(solveButton, BorderLayout.EAST);

        panel.add(title, BorderLayout.NORTH);
        panel.add(new JScrollPane(requestTable), BorderLayout.CENTER);
        panel.add(buttonRow, BorderLayout.SOUTH);
        return panel;
    }

    // Creates the result summary, movement table, and graph.
    private JPanel createResultsPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 224, 230)),
                new EmptyBorder(16, 16, 16, 16)));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("SSTF Results");
        title.setFont(new Font("Arial", Font.BOLD, 19));
        title.setAlignmentX(CENTER_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(14));

        JPanel summary = new JPanel(new java.awt.GridLayout(1, 3, 10, 0));
        summary.setBackground(Color.WHITE);

        sequenceLabel = new JLabel("-");
        totalLabel = new JLabel("0");
        averageLabel = new JLabel("0.00");

        summary.add(createSummaryBox("Seek Sequence", sequenceLabel));
        summary.add(createSummaryBox("Total Head Movement", totalLabel));
        summary.add(createSummaryBox("Average Seek Distance", averageLabel));

        panel.add(summary);
        panel.add(Box.createVerticalStrut(18));

        JLabel tableTitle = new JLabel("Step-by-Step Head Movement");
        tableTitle.setFont(new Font("Arial", Font.BOLD, 15));
        panel.add(tableTitle);
        panel.add(Box.createVerticalStrut(6));

        resultModel = new DefaultTableModel(
                new Object[]{"Step", "Current Head", "Selected Request", "Head Movement"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        resultTable = new JTable(resultModel);
        resultTable.setRowHeight(26);
        resultTable.getTableHeader().setReorderingAllowed(false);
        panel.add(new JScrollPane(resultTable));
        panel.add(Box.createVerticalStrut(18));

        JLabel graphTitle = new JLabel("Disk Head Movement Path");
        graphTitle.setFont(new Font("Arial", Font.BOLD, 15));
        graphTitle.setAlignmentX(CENTER_ALIGNMENT);
        panel.add(graphTitle);
        panel.add(Box.createVerticalStrut(6));

        graphPanel = new DiskGraphPanel();
        panel.add(graphPanel);

        return panel;
    }

    private JPanel createSummaryBox(String title, JLabel value) {
        JPanel box = new JPanel();
        box.setBackground(new Color(248, 249, 250));
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 224, 230)),
                new EmptyBorder(10, 8, 10, 8)));
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Arial", Font.BOLD, 12));
        heading.setForeground(new Color(90, 98, 105));
        heading.setAlignmentX(CENTER_ALIGNMENT);

        value.setFont(new Font("Arial", Font.BOLD, 17));
        value.setHorizontalAlignment(SwingConstants.CENTER);
        value.setAlignmentX(CENTER_ALIGNMENT);

        box.add(heading);
        box.add(Box.createVerticalStrut(8));
        box.add(value);
        return box;
    }

    // Generates the number of request rows selected by the user.
    private void generateRequestTable() {
        Integer diskSize = readInteger(diskSizeField.getText());
        Integer head = readInteger(headField.getText());
        Integer count = readInteger(requestCountField.getText());

        if (diskSize == null || diskSize <= 0) {
            showMessage("Disk size must be a whole number greater than 0.");
            return;
        }

        if (head == null || head < 0 || head >= diskSize) {
            showMessage("Initial head position must be from 0 to " + (diskSize - 1) + ".");
            return;
        }

        if (count == null || count < 0 || count > 100) {
            showMessage("Number of requests must be from 0 to 100.");
            return;
        }

        requestModel.setRowCount(0);

        for (int i = 1; i <= count; i++) {
            requestModel.addRow(new Object[]{i, ""});
        }

        resultsPanel.setVisible(false);
        revalidate();
        repaint();
    }

    // Fills the inputs with a sample problem.
    private void loadSampleData() {
        diskSizeField.setText("200");
        headField.setText("50");
        requestCountField.setText("4");

        requestModel.setRowCount(0);
        requestModel.addRow(new Object[]{1, 40});
        requestModel.addRow(new Object[]{2, 10});
        requestModel.addRow(new Object[]{3, 60});
        requestModel.addRow(new Object[]{4, 80});

        resultsPanel.setVisible(false);
        revalidate();
        repaint();
    }

    // Clears all inputs and previous results.
    private void resetAll() {
        diskSizeField.setText("");
        headField.setText("");
        requestCountField.setText("");
        requestModel.setRowCount(0);
        resultModel.setRowCount(0);

        sequenceLabel.setText("-");
        totalLabel.setText("0");
        averageLabel.setText("0.00");
        graphPanel.setPath(new ArrayList<Integer>(), 1);

        resultsPanel.setVisible(false);
        revalidate();
        repaint();
    }

    // Reads and checks the inputs, then runs SSTF.
    private void calculateSSTF() {
        // Commit the value in the active table cell before reading the requests.
        if (requestTable.isEditing()) {
            requestTable.getCellEditor().stopCellEditing();
        }

        Integer diskSize = readInteger(diskSizeField.getText());
        Integer initialHead = readInteger(headField.getText());
        Integer requestCount = readInteger(requestCountField.getText());

        if (diskSize == null || diskSize <= 0) {
            showMessage("Enter a valid disk size greater than 0.");
            return;
        }

        if (initialHead == null || initialHead < 0 || initialHead >= diskSize) {
            showMessage("Initial head position must be from 0 to " + (diskSize - 1) + ".");
            return;
        }

        if (requestCount == null || requestCount < 0 || requestCount > 100) {
            showMessage("Number of requests must be from 0 to 100.");
            return;
        }

        if (requestModel.getRowCount() != requestCount) {
            showMessage("Click Generate Request Table after changing the number of requests.");
            return;
        }

        ArrayList<Integer> requests = new ArrayList<>();

        for (int i = 0; i < requestCount; i++) {
            Object value = requestModel.getValueAt(i, 1);
            Integer request = readInteger(value == null ? "" : value.toString());

            if (request == null) {
                showMessage("Enter a whole number for Request " + (i + 1) + ".");
                return;
            }

            if (request < 0 || request >= diskSize) {
                showMessage("Request " + (i + 1) + " must be from 0 to " + (diskSize - 1) + ".");
                return;
            }

            requests.add(request);
        }

        // The algorithm returns the initial head followed by the service order.
        ArrayList<Integer> sequence = SSTFScheduler.solve(requests, initialHead);

        displayResults(sequence, requests.size(), diskSize);
    }

    // Displays the seek sequence, movement for each step, and computed totals.
    private void displayResults(ArrayList<Integer> sequence, int requestCount, int diskSize) {
        resultModel.setRowCount(0);

        int totalMovement = 0;

        for (int i = 1; i < sequence.size(); i++) {
            int currentHead = sequence.get(i - 1);
            int selectedRequest = sequence.get(i);
            int movement = Math.abs(currentHead - selectedRequest);

            totalMovement += movement;
            resultModel.addRow(new Object[]{
                    i, currentHead, selectedRequest, movement
            });
        }

        StringBuilder seekSequence = new StringBuilder();

        for (int i = 0; i < sequence.size(); i++) {
            if (i > 0) {
                seekSequence.append(" -> ");
            }
            seekSequence.append(sequence.get(i));
        }

        double average = requestCount == 0
                ? 0.0
                : (double) totalMovement / requestCount;

        sequenceLabel.setText("<html><div style='text-align:center'>"
                + seekSequence.toString() + "</div></html>");
        totalLabel.setText(totalMovement + " cylinders");
        averageLabel.setText(String.format("%.2f", average));

        if (requestCount == 0) {
            resultModel.addRow(new Object[]{"-", "-", "No requests", 0});
        }

        graphPanel.setPath(sequence, diskSize);
        resultsPanel.setVisible(true);
        revalidate();
        repaint();
    }

    private Integer readInteger(String text) {
        try {
            if (text == null || text.trim().isEmpty()) {
                return null;
            }
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid Input",
                JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            Main window = new Main();
            window.setVisible(true);
        });
    }

    // Draws the seek path like the disk-scheduling diagram used in the presentation.
    // Cylinders are arranged horizontally; each arrow moves one step lower.
    private static class DiskGraphPanel extends JPanel {
        private ArrayList<Integer> path = new ArrayList<>();
        private int diskSize = 200;

        private final Color[] arrowColors = {
                new Color(46, 125, 50),
                new Color(142, 36, 170),
                new Color(239, 108, 0),
                new Color(104, 159, 56),
                new Color(46, 125, 176),
                new Color(3, 155, 229),
                new Color(230, 81, 0)
        };

        public DiskGraphPanel() {
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(new Color(220, 224, 230)));
            setPreferredSize(new Dimension(960, 300));
        }

        public void setPath(ArrayList<Integer> newPath, int newDiskSize) {
            path = new ArrayList<>(newPath);
            diskSize = Math.max(1, newDiskSize);

            int numberOfMoves = Math.max(0, path.size() - 1);
            int graphHeight = Math.max(320, 500 + numberOfMoves * 48);
            setPreferredSize(new Dimension(960, graphHeight));
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);

            Graphics2D g = (Graphics2D) graphics;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int left = 55;
            int right = 30;
            int width = getWidth();
            int graphWidth = width - left - right;
            int maxCylinder = diskSize - 1;
            int rowGap = 48;

            // Collect the initial head, requested cylinders, and both disk endpoints.
            // TreeSet keeps the cylinder labels in increasing order and removes duplicates.
            TreeSet<Integer> cylinderMarks = new TreeSet<>();
            cylinderMarks.add(0);
            cylinderMarks.add(maxCylinder);
            cylinderMarks.addAll(path);

            // Prepare label positions and put close labels on different rows.
            FontMetrics metrics = g.getFontMetrics(new Font("Arial", Font.PLAIN, 12));
            ArrayList<Integer> labelValues = new ArrayList<>();
            ArrayList<Integer> labelRows = new ArrayList<>();
            ArrayList<Integer> labelLefts = new ArrayList<>();
            ArrayList<Integer> labelWidths = new ArrayList<>();
            ArrayList<Integer> rowRights = new ArrayList<>();

            for (int cylinder : cylinderMarks) {
                int x = cylinderX(cylinder, maxCylinder, left, graphWidth);
                int labelWidth = metrics.stringWidth(String.valueOf(cylinder)) + 10;
                int labelLeft = Math.max(left, Math.min(x - labelWidth / 2,
                        width - right - labelWidth));

                int row = 0;
                while (row < rowRights.size() && labelLeft <= rowRights.get(row) + 5) {
                    row++;
                }
                if (row == rowRights.size()) {
                    rowRights.add(labelLeft + labelWidth);
                } else {
                    rowRights.set(row, labelLeft + labelWidth);
                }

                labelValues.add(cylinder);
                labelRows.add(row);
                labelLefts.add(labelLeft);
                labelWidths.add(labelWidth);
            }

            int axisY = 38 + rowRights.size() * 18 + 10;
            int firstMoveY = axisY + 34;
            int lastMoveY = firstMoveY + Math.max(0, path.size() - 1) * rowGap;
            int graphBottom = lastMoveY + 35;

            // Draw the main horizontal cylinder line.
            g.setColor(new Color(35, 55, 90));
            g.setStroke(new BasicStroke(2));
            g.drawLine(left, axisY, width - right, axisY);

            // Draw each cylinder tick, dashed guide, and its number.
            for (int i = 0; i < labelValues.size(); i++) {
                int cylinder = labelValues.get(i);
                int x = cylinderX(cylinder, maxCylinder, left, graphWidth);

                g.setColor(new Color(40, 90, 125));
                g.setStroke(new BasicStroke(1.5f));
                g.drawLine(x, axisY - 7, x, axisY + 7);

                // Dashed guides make it easier to follow each cylinder position.
                float[] dash = {7.0f, 5.0f};
                g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT,
                        BasicStroke.JOIN_MITER, 10.0f, dash, 0.0f));
                g.drawLine(x, axisY + 8, x, graphBottom);

                g.setStroke(new BasicStroke(1));
                g.setColor(Color.BLACK);
                int labelY = 38 + labelRows.get(i) * 18;
                g.drawString(String.valueOf(cylinder), labelLefts.get(i) + 5, labelY);
            }

            // Draw one arrow for each head movement, moving downward in service order.
            if (path.size() == 1) {
                int x = cylinderX(path.get(0), maxCylinder, left, graphWidth);
                int y = firstMoveY;
                g.setColor(new Color(13, 110, 253));
                g.fillOval(x - 5, y - 5, 10, 10);
                g.setColor(Color.DARK_GRAY);
                g.drawString("Initial head - no requests to service", left, graphBottom - 5);
            } else if (path.size() > 1) {
                for (int i = 1; i < path.size(); i++) {
                    int from = path.get(i - 1);
                    int to = path.get(i);

                    int x1 = cylinderX(from, maxCylinder, left, graphWidth);
                    int x2 = cylinderX(to, maxCylinder, left, graphWidth);
                    int y1 = firstMoveY + (i - 1) * rowGap;
                    int y2 = firstMoveY + i * rowGap;

                    Color arrowColor = arrowColors[(i - 1) % arrowColors.length];
                    g.setColor(arrowColor);
                    g.setStroke(new BasicStroke(2.5f));
                    g.drawLine(x1, y1, x2, y2);
                    drawArrowHead(g, x1, y1, x2, y2);

                    // Mark the destination of this movement.
                    g.fillOval(x2 - 3, y2 - 3, 6, 6);
                }
            } else {
                g.setColor(Color.DARK_GRAY);
                g.drawString("No path to display", left, axisY + 35);
            }

            // Axis title and service-order note.
            g.setColor(Color.DARK_GRAY);
            g.setFont(new Font("Arial", Font.BOLD, 12));
            g.drawString("Cylinder Number", left, 16);
            g.setFont(new Font("Arial", Font.PLAIN, 11));
            g.drawString("Each arrow represents the next SSTF request in service order.",
                    left, graphBottom + 18);
        }

        private int cylinderX(int cylinder, int maxCylinder, int left, int graphWidth) {
            if (maxCylinder <= 0) {
                return left + graphWidth / 2;
            }
            return left + (int) Math.round((double) cylinder / maxCylinder * graphWidth);
        }

        // Draws a small arrowhead at the end of a movement line.
        private void drawArrowHead(Graphics2D g, int x1, int y1, int x2, int y2) {
            double angle = Math.atan2(y2 - y1, x2 - x1);
            int arrowLength = 11;
            double spread = Math.toRadians(28);

            int xA = (int) (x2 - arrowLength * Math.cos(angle - spread));
            int yA = (int) (y2 - arrowLength * Math.sin(angle - spread));
            int xB = (int) (x2 - arrowLength * Math.cos(angle + spread));
            int yB = (int) (y2 - arrowLength * Math.sin(angle + spread));

            g.drawLine(x2, y2, xA, yA);
            g.drawLine(x2, y2, xB, yB);
        }
    }
}
