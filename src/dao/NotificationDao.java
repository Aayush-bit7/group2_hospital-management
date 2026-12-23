package dao;

import java.util.List;
import model.Notification;
import model.NotificationSetting;

/**
 * What the app can do with patient notifications in the database.
 *
 * @author abhas
 */
public interface NotificationDao {

    void addNewNotifications(int userId);

    List<Notification> getNotifications(int userId);

    boolean setRead(int notificationId, boolean read);

    NotificationSetting getSetting(int userId);

    boolean saveSetting(NotificationSetting setting);
}
