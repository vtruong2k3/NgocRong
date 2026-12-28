package network;

import utils.Logger;

/**
 * Việc server tự xếp vào luồng gói tin của một phiên (P1-11).
 * Client không tạo được lớp này vì nó chỉ tồn tại phía server.
 */
public final class InternalTaskMessage extends Message {

    private final Runnable task;

    public InternalTaskMessage(Runnable task) {
        super(0);
        this.task = task;
    }

    void run() {
        if (task == null) {
            return;
        }
        try {
            task.run();
        } catch (Throwable t) {
            Logger.error("Internal task lỗi: " + t + "\n");
        }
    }
}
