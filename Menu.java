import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Menu {
    private PackageManager manager;
    private Scanner scanner;
    private boolean running;

    public Menu() {
        this.manager = new PackageManager();
        this.scanner = new Scanner(System.in);
        this.running = true;
    }

    public void start() {
        System.out.println("========================================");
        System.out.println("      快递包裹查询管理系统 v1.0");
        System.out.println("========================================");
        System.out.println();
        
        while (running) {
            if (!manager.isLoggedIn()) {
                showLoginMenu();
            } else {
                showMainMenu();
            }
        }
        
        System.out.println("\n感谢使用快递包裹查询管理系统，再见！");
        scanner.close();
    }

    private void showLoginMenu() {
        System.out.println("----- 登录界面 -----");
        System.out.println("1. 用户登录");
        System.out.println("0. 退出系统");
        System.out.print("请选择: ");
        
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                login();
                break;
            case "0":
                running = false;
                break;
            default:
                System.out.println("输入无效，请重新选择。");
        }
        System.out.println();
    }

    private void login() {
        System.out.print("请输入用户名: ");
        String username = scanner.nextLine().trim();
        System.out.print("请输入密码: ");
        String password = scanner.nextLine();
        
        if (manager.login(username, password)) {
            System.out.println("\n登录成功！欢迎您, " + manager.getCurrentUser().getRealName() + 
                              " (" + manager.getCurrentUser().getRole() + ")");
        } else {
            System.out.println("登录失败！用户名或密码错误。");
        }
    }

    private void showMainMenu() {
        System.out.println("----- 主菜单 -----");
        System.out.println("当前用户: " + manager.getCurrentUser().getRealName() + 
                          " [" + manager.getCurrentUser().getRole() + "]");
        System.out.println();
        System.out.println("1. 录入包裹信息");
        System.out.println("2. 查询包裹");
        System.out.println("3. 修改签收状态");
        System.out.println("4. 统计分析");
        System.out.println("5. 导出包裹信息");
        if (manager.isAdmin()) {
            System.out.println("6. 系统管理");
        }
        System.out.println("8. 查看所有包裹");
        System.out.println("9. 切换用户/退出登录");
        System.out.println("0. 退出系统");
        System.out.print("请选择: ");
        
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                addPackage();
                break;
            case "2":
                queryPackage();
                break;
            case "3":
                signPackage();
                break;
            case "4":
                showStatistics();
                break;
            case "5":
                exportPackages();
                break;
            case "6":
                if (manager.isAdmin()) {
                    showAdminMenu();
                } else {
                    System.out.println("权限不足！只有管理员可以访问。");
                }
                break;
            case "8":
                listAllPackages();
                break;
            case "9":
                manager.logout();
                System.out.println("已退出登录。");
                break;
            case "0":
                running = false;
                break;
            default:
                System.out.println("输入无效，请重新选择。");
        }
        System.out.println();
    }

    private void addPackage() {
        System.out.println("\n----- 录入包裹信息 -----");
        
        System.out.print("请输入包裹单号: ");
        String packageNumber = scanner.nextLine().trim();
        
        if (packageNumber.isEmpty()) {
            System.out.println("包裹单号不能为空！");
            return;
        }
        
        if (manager.findPackageByNumber(packageNumber) != null) {
            System.out.println("错误：该包裹单号已存在！");
            return;
        }
        
        System.out.print("请输入寄件人姓名: ");
        String senderName = scanner.nextLine().trim();
        if (senderName.isEmpty()) {
            System.out.println("寄件人姓名不能为空！");
            return;
        }
        
        System.out.print("请输入寄件人电话: ");
        String senderPhone = scanner.nextLine().trim();
        if (senderPhone.isEmpty()) {
            System.out.println("寄件人电话不能为空！");
            return;
        }
        
        System.out.print("请输入收件人姓名: ");
        String receiverName = scanner.nextLine().trim();
        if (receiverName.isEmpty()) {
            System.out.println("收件人姓名不能为空！");
            return;
        }
        
        System.out.print("请输入收件人电话: ");
        String receiverPhone = scanner.nextLine().trim();
        if (receiverPhone.isEmpty()) {
            System.out.println("收件人电话不能为空！");
            return;
        }
        
        System.out.print("请输入收件地址: ");
        String receiverAddress = scanner.nextLine().trim();
        if (receiverAddress.isEmpty()) {
            System.out.println("收件地址不能为空！");
            return;
        }
        
        System.out.print("请输入包裹类型 (如: 普通件/加急件/生鲜件/大件等): ");
        String packageType = scanner.nextLine().trim();
        if (packageType.isEmpty()) {
            packageType = "普通件";
            System.out.println("包裹类型为空，已自动设置为: 普通件");
        }
        
        System.out.print("请输入包裹重量(kg): ");
        String weightStr = scanner.nextLine().trim();
        double weight = 0;
        try {
            weight = Double.parseDouble(weightStr);
            if (weight < 0) {
                System.out.println("重量不能为负数！");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("重量输入无效，请输入数字！");
            return;
        }
        
        Package pkg = new Package(packageNumber, senderName, senderPhone,
                                   receiverName, receiverPhone, receiverAddress,
                                   packageType, weight);
        
        if (manager.addPackage(pkg)) {
            System.out.println("包裹信息录入成功！");
        } else {
            System.out.println("包裹信息录入失败！");
        }
    }

    private void queryPackage() {
        System.out.println("\n----- 查询包裹 -----");
        System.out.println("1. 按包裹单号查询");
        System.out.println("2. 按手机号查询");
        System.out.println("0. 返回上一级");
        System.out.print("请选择查询方式: ");
        
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                queryByNumber();
                break;
            case "2":
                queryByPhone();
                break;
            case "0":
                return;
            default:
                System.out.println("输入无效。");
        }
    }

    private void queryByNumber() {
        System.out.print("请输入包裹单号: ");
        String packageNumber = scanner.nextLine().trim();
        
        Package pkg = manager.findPackageByNumber(packageNumber);
        if (pkg != null) {
            System.out.println("\n查询结果:");
            System.out.println("----------------------------------------");
            System.out.println(pkg);
            System.out.println("----------------------------------------");
        } else {
            System.out.println("未找到该包裹单号的记录。");
        }
    }

    private void queryByPhone() {
        System.out.print("请输入手机号 (寄件人或收件人): ");
        String phone = scanner.nextLine().trim();
        
        List<Package> packages = manager.findPackagesByPhone(phone);
        if (packages.isEmpty()) {
            System.out.println("未找到该手机号相关的包裹记录。");
        } else {
            System.out.println("\n查询结果: 共找到 " + packages.size() + " 个包裹");
            System.out.println("----------------------------------------");
            for (int i = 0; i < packages.size(); i++) {
                System.out.println((i + 1) + ". ");
                System.out.println(packages.get(i));
                if (i < packages.size() - 1) {
                    System.out.println();
                }
            }
            System.out.println("----------------------------------------");
        }
    }

    private void signPackage() {
        System.out.println("\n----- 签收包裹 -----");
        System.out.print("请输入要签收的包裹单号: ");
        String packageNumber = scanner.nextLine().trim();
        
        Package pkg = manager.findPackageByNumber(packageNumber);
        if (pkg == null) {
            System.out.println("未找到该包裹单号的记录。");
            return;
        }
        
        if (pkg.isSigned()) {
            System.out.println("该包裹已签收！签收时间: " + pkg.getSignTime());
            return;
        }
        
        System.out.println("\n包裹信息:");
        System.out.println("----------------------------------------");
        System.out.println(pkg);
        System.out.println("----------------------------------------");
        
        System.out.print("请输入签收人姓名: ");
        String signPerson = scanner.nextLine().trim();
        
        if (manager.signPackage(packageNumber, signPerson)) {
            System.out.println("签收成功！");
        } else {
            System.out.println("签收失败！");
        }
    }

    private void showStatistics() {
        System.out.println("\n----- 统计分析 -----");
        System.out.println("1. 按包裹类型统计");
        System.out.println("2. 按签收状态统计");
        System.out.println("0. 返回上一级");
        System.out.print("请选择统计方式: ");
        
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                showTypeStatistics();
                break;
            case "2":
                showStatusStatistics();
                break;
            case "0":
                return;
            default:
                System.out.println("输入无效。");
        }
    }

    private void showTypeStatistics() {
        Map<String, Integer> stats = manager.getStatisticsByType();
        if (stats.isEmpty()) {
            System.out.println("暂无统计数据。");
            return;
        }
        
        System.out.println("\n按包裹类型统计结果:");
        System.out.println("----------------------------------------");
        for (Map.Entry<String, Integer> entry : stats.entrySet()) {
            System.out.printf("%s: %d 件\n", entry.getKey(), entry.getValue());
        }
        System.out.println("----------------------------------------");
    }

    private void showStatusStatistics() {
        Map<String, Integer> stats = manager.getStatisticsByStatus();
        System.out.println("\n按签收状态统计结果:");
        System.out.println("----------------------------------------");
        for (Map.Entry<String, Integer> entry : stats.entrySet()) {
            System.out.printf("%s: %d 件\n", entry.getKey(), entry.getValue());
        }
        System.out.println("----------------------------------------");
    }

    private void exportPackages() {
        System.out.println("\n----- 导出包裹信息 -----");
        System.out.print("请输入导出文件路径 (如: packages.csv): ");
        String filePath = scanner.nextLine().trim();
        
        if (filePath.isEmpty()) {
            System.out.println("文件路径不能为空！");
            return;
        }
        
        if (!filePath.toLowerCase().endsWith(".csv")) {
            filePath += ".csv";
        }
        
        if (manager.exportPackagesToCSV(filePath)) {
            System.out.println("导出成功！文件已保存至: " + filePath);
        } else {
            System.out.println("导出失败！");
        }
    }

    private void listAllPackages() {
        List<Package> packages = manager.getAllPackages();
        if (packages.isEmpty()) {
            System.out.println("暂无包裹记录。");
            return;
        }
        
        System.out.println("\n----- 所有包裹列表 (共 " + packages.size() + " 个) -----");
        System.out.println("----------------------------------------");
        for (int i = 0; i < packages.size(); i++) {
            System.out.println("\n第 " + (i + 1) + " 个包裹:");
            System.out.println(packages.get(i));
            if (i < packages.size() - 1) {
                System.out.println("\n----------------------------------------");
            }
        }
    }

    private void showAdminMenu() {
        while (true) {
            System.out.println("\n----- 系统管理 -----");
            System.out.println("1. 添加新用户");
            System.out.println("2. 查看所有用户");
            System.out.println("3. 删除包裹");
            System.out.println("0. 返回上一级");
            System.out.print("请选择: ");
            
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    addUser();
                    break;
                case "2":
                    listAllUsers();
                    break;
                case "3":
                    deletePackage();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("输入无效。");
            }
        }
    }

    private void addUser() {
        System.out.println("\n----- 添加新用户 -----");
        
        System.out.print("请输入用户名: ");
        String username = scanner.nextLine().trim();
        
        if (username.isEmpty()) {
            System.out.println("用户名不能为空！");
            return;
        }
        
        System.out.print("请输入密码: ");
        String password = scanner.nextLine().trim();
        
        if (password.isEmpty()) {
            System.out.println("密码不能为空！");
            return;
        }
        
        System.out.print("请输入真实姓名: ");
        String realName = scanner.nextLine().trim();
        
        System.out.print("请输入联系电话: ");
        String phone = scanner.nextLine().trim();
        
        System.out.print("请输入角色 (管理员/普通用户，默认普通用户): ");
        String role = scanner.nextLine().trim();
        if (role.isEmpty()) {
            role = "普通用户";
        } else if (!"管理员".equals(role) && !"普通用户".equals(role)) {
            System.out.println("角色输入无效，将默认设置为普通用户。");
            role = "普通用户";
        }
        
        User user = new User(username, password, realName, phone, role);
        
        if (manager.addUser(user)) {
            System.out.println("用户添加成功！");
        } else {
            System.out.println("用户添加失败！用户名可能已存在。");
        }
    }

    private void listAllUsers() {
        List<User> users = manager.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("暂无用户记录。");
            return;
        }
        
        System.out.println("\n----- 所有用户列表 -----");
        System.out.println("----------------------------------------");
        for (User user : users) {
            System.out.println(user);
        }
    }

    private void deletePackage() {
        System.out.print("请输入要删除的包裹单号: ");
        String packageNumber = scanner.nextLine().trim();
        
        Package pkg = manager.findPackageByNumber(packageNumber);
        if (pkg == null) {
            System.out.println("未找到该包裹单号的记录。");
            return;
        }
        
        System.out.println("\n包裹信息:");
        System.out.println(pkg);
        System.out.print("\n确认删除？(y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        
        if ("y".equals(confirm) || "yes".equals(confirm)) {
            if (manager.deletePackage(packageNumber)) {
                System.out.println("删除成功！");
            } else {
                System.out.println("删除失败！");
            }
        } else {
            System.out.println("已取消删除操作。");
        }
    }
}
