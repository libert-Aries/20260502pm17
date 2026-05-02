import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PackageManager {
    private List<Package> packages;
    private List<User> users;
    private User currentUser;

    public PackageManager() {
        this.packages = IOUtil.loadPackages();
        this.users = IOUtil.loadUsers();
        this.currentUser = null;
    }

    public boolean login(String username, String password) {
        if (username == null || password == null || username.trim().isEmpty()) {
            return false;
        }
        for (User user : users) {
            if (user.getUsername().equals(username.trim()) && 
                user.getPassword().equals(password)) {
                this.currentUser = user;
                return true;
            }
        }
        return false;
    }

    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }

    public boolean addPackage(Package pkg) {
        if (pkg == null || pkg.getPackageNumber() == null || 
            pkg.getPackageNumber().trim().isEmpty()) {
            return false;
        }
        String newPackageNumber = pkg.getPackageNumber().trim();
        for (Package existingPkg : packages) {
            if (existingPkg.getPackageNumber() != null && 
                existingPkg.getPackageNumber().trim().equals(newPackageNumber)) {
                return false;
            }
        }
        pkg.setPackageNumber(newPackageNumber);
        packages.add(pkg);
        return IOUtil.savePackages(packages);
    }

    public Package findPackageByNumber(String packageNumber) {
        if (packageNumber == null || packageNumber.trim().isEmpty()) {
            return null;
        }
        String searchNumber = packageNumber.trim();
        for (Package pkg : packages) {
            if (pkg.getPackageNumber() != null && 
                pkg.getPackageNumber().trim().equals(searchNumber)) {
                return pkg;
            }
        }
        return null;
    }

    public List<Package> findPackagesByPhone(String phone) {
        List<Package> result = new ArrayList<>();
        if (phone == null || phone.trim().isEmpty()) {
            return result;
        }
        String searchPhone = phone.trim();
        for (Package pkg : packages) {
            if (pkg.getSenderPhone() != null && pkg.getSenderPhone().trim().equals(searchPhone)) {
                result.add(pkg);
            } else if (pkg.getReceiverPhone() != null && pkg.getReceiverPhone().trim().equals(searchPhone)) {
                result.add(pkg);
            }
        }
        return result;
    }

    public boolean signPackage(String packageNumber, String signPerson) {
        Package pkg = findPackageByNumber(packageNumber);
        if (pkg == null) {
            return false;
        }
        if (pkg.isSigned()) {
            return false;
        }
        pkg.signPackage(signPerson);
        return IOUtil.savePackages(packages);
    }

    public Map<String, Integer> getStatisticsByType() {
        Map<String, Integer> stats = new HashMap<>();
        for (Package pkg : packages) {
            String type = pkg.getPackageType();
            if (type == null || type.trim().isEmpty()) {
                type = "未分类";
            }
            stats.put(type, stats.getOrDefault(type, 0) + 1);
        }
        return stats;
    }

    public Map<String, Integer> getStatisticsByStatus() {
        Map<String, Integer> stats = new HashMap<>();
        int signedCount = 0;
        int unsignedCount = 0;
        for (Package pkg : packages) {
            if (pkg.isSigned()) {
                signedCount++;
            } else {
                unsignedCount++;
            }
        }
        stats.put("已签收", signedCount);
        stats.put("未签收", unsignedCount);
        stats.put("总计", packages.size());
        return stats;
    }

    public List<Package> getAllPackages() {
        return new ArrayList<>(packages);
    }

    public boolean deletePackage(String packageNumber) {
        if (!isAdmin()) {
            return false;
        }
        Package pkg = findPackageByNumber(packageNumber);
        if (pkg == null) {
            return false;
        }
        packages.remove(pkg);
        return IOUtil.savePackages(packages);
    }

    public boolean addUser(User user) {
        if (!isAdmin()) {
            return false;
        }
        if (user == null || user.getUsername() == null || 
            user.getUsername().trim().isEmpty()) {
            return false;
        }
        for (User existingUser : users) {
            if (existingUser.getUsername().equals(user.getUsername().trim())) {
                return false;
            }
        }
        users.add(user);
        return IOUtil.saveUsers(users);
    }

    public List<User> getAllUsers() {
        if (!isAdmin()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(users);
    }

    public boolean exportPackagesToCSV(String filePath) {
        return IOUtil.exportToCSV(packages, filePath);
    }

    public int getPackageCount() {
        return packages.size();
    }
}
