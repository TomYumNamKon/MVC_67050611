package app;
import controller.AppController;
import model.DataStore;

public class Main {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            view.FontUtil.applyThaiCapableUIFont(16f); // ฟอนต์ไทยอ่านง่าย
            DataStore store = new DataStore();         // Model
            AppController controller = new AppController(store);
            controller.showLogin();                    // เริ่มที่หน้า Login
        });
    }
}
