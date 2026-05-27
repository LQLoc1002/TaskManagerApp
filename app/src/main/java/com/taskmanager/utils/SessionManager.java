package com.taskmanager.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * SessionManager - Quản lý phiên đăng nhập người dùng
 *
 * Lưu trữ thông tin phiên đăng nhập vào SharedPreferences để duy trì
 * trạng thái đăng nhập giữa các lần mở ứng dụng.
 * Được dùng ở hầu hết các Activity/Fragment để lấy thông tin user hiện tại.
 *
 * Dữ liệu lưu trữ:
 *  - userId    : ID người dùng trong DB
 *  - username  : Tên đăng nhập
 *  - fullName  : Họ và tên đầy đủ
 *  - role      : Vai trò (admin/member)
 *  - isLoggedIn: Trạng thái đăng nhập
 */
public class SessionManager {

    // Tên file SharedPreferences
    private static final String PREF_NAME       = "TaskManagerSession";

    // Các key lưu trong SharedPreferences
    private static final String KEY_USER_ID     = "userId";
    private static final String KEY_USERNAME    = "username";
    private static final String KEY_FULLNAME    = "fullName";
    private static final String KEY_ROLE        = "role";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    /**
     * Khởi tạo SessionManager.
     * Nên dùng Activity/Application context, không dùng Fragment context
     * để tránh memory leak.
     *
     * @param context Android Context
     */
    public SessionManager(Context context) {
        prefs  = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    /**
     * Lưu thông tin phiên đăng nhập sau khi user đăng nhập thành công.
     * Được gọi từ LoginActivity sau khi xác thực thành công với DB.
     *
     * @param userId   ID người dùng trong bảng users
     * @param username Tên đăng nhập
     * @param fullName Họ và tên đầy đủ
     * @param role     Vai trò: "admin" hoặc "member"
     */
    public void saveSession(int userId, String username, String fullName, String role) {
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_USERNAME, username);
        editor.putString(KEY_FULLNAME, fullName);
        editor.putString(KEY_ROLE, role);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply(); // apply() bất đồng bộ, nhanh hơn commit()
    }

    /**
     * Xóa toàn bộ dữ liệu phiên đăng nhập (đăng xuất).
     * Được gọi từ MainActivity khi người dùng chọn "Đăng xuất".
     */
    public void clearSession() {
        editor.clear();
        editor.apply();
    }

    /**
     * Kiểm tra người dùng có đang đăng nhập không.
     * Được dùng ở SplashActivity để quyết định chuyển đến Login hay Main.
     *
     * @return true nếu đã đăng nhập, false nếu chưa
     */
    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    /**
     * Lấy ID người dùng đang đăng nhập.
     *
     * @return userId, hoặc -1 nếu chưa đăng nhập
     */
    public int getUserId() {
        return prefs.getInt(KEY_USER_ID, -1);
    }

    /**
     * Lấy tên đăng nhập của người dùng hiện tại.
     *
     * @return username, hoặc chuỗi rỗng nếu chưa đăng nhập
     */
    public String getUsername() {
        return prefs.getString(KEY_USERNAME, "");
    }

    /**
     * Lấy họ và tên đầy đủ để hiển thị trên UI.
     *
     * @return fullName, hoặc chuỗi rỗng nếu chưa đăng nhập
     */
    public String getFullName() {
        return prefs.getString(KEY_FULLNAME, "");
    }

    /**
     * Lấy vai trò của người dùng hiện tại.
     * Dùng để kiểm tra quyền hạn trong các tính năng quản lý dự án, thành viên.
     *
     * @return "admin" hoặc "member" (mặc định là "member" nếu chưa đăng nhập)
     */
    public String getRole() {
        return prefs.getString(KEY_ROLE, "member");
    }
}
