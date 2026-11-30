package sstf;

import app.AlgorithmModule;
import javax.swing.JPanel;

/** Owner: Dela Cruz, Jerome Antonio P. */

public final class SstfModule implements AlgorithmModule {

    @Override
    public String getName() {
        return "Shortest Seek Time First (SSTF)";
    }

    @Override
    public String getCategory() {
        return "Disk";
    }

    @Override
    public JPanel createPanel(Runnable backToMenu) {
        return new SstfPanel(backToMenu);
    }
}
