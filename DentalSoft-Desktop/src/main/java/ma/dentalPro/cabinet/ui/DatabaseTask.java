package ma.dentalPro.cabinet.ui;

import java.awt.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import javax.swing.*;

/** Le dialogue modal protège la connexion partagée et laisse Swing traiter les événements. */
public final class DatabaseTask {
  private DatabaseTask() {}

  public static <T> T run(Component owner, String title, Callable<T> task) throws Exception {
    if (!SwingUtilities.isEventDispatchThread()) return task.call();
    var dialog =
        new JDialog(
            SwingUtilities.getWindowAncestor(owner), title, Dialog.ModalityType.APPLICATION_MODAL);
    dialog.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    var progress = new JProgressBar();
    progress.setIndeterminate(true);
    progress.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
    dialog.add(progress);
    dialog.pack();
    dialog.setLocationRelativeTo(owner);
    var worker =
        new SwingWorker<T, Void>() {
          protected T doInBackground() throws Exception {
            return task.call();
          }

          protected void done() {
            dialog.dispose();
          }
        };
    // Évite de faire clignoter le dialogue pour les lectures locales rapides.
    var delay =
        new Timer(
            220,
            e -> {
              if (!worker.isDone()) dialog.setVisible(true);
            });
    delay.setRepeats(false);
    var loop = Toolkit.getDefaultToolkit().getSystemEventQueue().createSecondaryLoop();
    worker.addPropertyChangeListener(
        e -> {
          if ("state".equals(e.getPropertyName()) && e.getNewValue() == SwingWorker.StateValue.DONE)
            loop.exit();
        });
    var window = owner instanceof Window w ? w : SwingUtilities.getWindowAncestor(owner);
    boolean enabled = window != null && window.isEnabled();
    if (enabled) window.setEnabled(false);
    delay.start();
    worker.execute();
    try {
      loop.enter();
      try {
        return worker.get();
      } catch (ExecutionException e) {
        if (e.getCause() instanceof Exception ex) throw ex;
        throw e;
      }
    } finally {
      delay.stop();
      dialog.dispose();
      if (enabled) window.setEnabled(true);
    }
  }

  public static String message(Exception e) {
    if (e instanceof java.sql.SQLException sql) {
      System.err.println("MySQL SQLState=" + sql.getSQLState() + " code=" + sql.getErrorCode());
      if (sql.getErrorCode() == 1062)
        return "Cette valeur existe déjà. Vérifiez l’identifiant ou la référence.";
      if (sql.getSQLState() != null && sql.getSQLState().startsWith("08"))
        return "Base momentanément indisponible. Vérifiez MySQL puis réessayez.";
      return "Modification ou lecture refusée par la base. Vérifiez les données puis réessayez.";
    }
    return e.getMessage() == null ? "Action interrompue." : e.getMessage();
  }
}
