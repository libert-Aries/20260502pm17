import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class IOUtil {
    private static final String PACKAGE_FILE = "packages.dat";
    private static final String USER_FILE = "users.dat";

    public static boolean savePackages(List<Package> packages) {
        if (packages == null) {
            packages = new ArrayList<>();
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(PACKAGE_FILE))) {
            oos.writeObject(packages);
            return true;
        } catch (IOException e) {
            System.err.println("保存包裹数据失败: " + e.getMessage());
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    public static List<Package> loadPackages() {
        File file = new File(PACKAGE_FILE);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(PACKAGE_FILE))) {
            Object obj = ois.readObject();
            if (obj instanceof List) {
                return (List<Package>) obj;
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("加载包裹数据失败: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    public static boolean saveUsers(List<User> users) {
        if (users == null) {
            users = new ArrayList<>();
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USER_FILE))) {
            oos.writeObject(users);
            return true;
        } catch (IOException e) {
            System.err.println("保存用户数据失败: " + e.getMessage());
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    public static List<User> loadUsers() {
        File file = new File(USER_FILE);
        if (!file.exists()) {
            List<User> defaultUsers = new ArrayList<>();
            defaultUsers.add(new User("admin", "123456", "管理员", "13800138000", "管理员"));
            saveUsers(defaultUsers);
            return defaultUsers;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(USER_FILE))) {
            Object obj = ois.readObject();
            if (obj instanceof List) {
                return (List<User>) obj;
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("加载用户数据失败: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    public static boolean exportToCSV(List<Package> packages, String filePath) {
        if (packages == null || packages.isEmpty()) {
            System.err.println("没有可导出的包裹数据");
            return false;
        }
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(filePath), "UTF-8"))) {
            String header = "包裹单号,寄件人,寄件人电话,收件人,收件人电话,收件地址,包裹类型,重量(kg),录入时间,是否签收,签收时间,签收人";
            writer.write(header);
            writer.newLine();
            for (Package pkg : packages) {
                writer.write(pkg.toCSVString());
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            System.err.println("导出CSV文件失败: " + e.getMessage());
            return false;
        }
    }

    public static String getPackageFilePath() {
        return PACKAGE_FILE;
    }

    public static String getUserFilePath() {
        return USER_FILE;
    }
}
