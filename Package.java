import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Package implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String packageNumber;
    private String senderName;
    private String senderPhone;
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    private String packageType;
    private double weight;
    private LocalDateTime createTime;
    private boolean signed;
    private LocalDateTime signTime;
    private String signPerson;

    public Package() {
        this.createTime = LocalDateTime.now();
        this.signed = false;
    }

    public Package(String packageNumber, String senderName, String senderPhone,
                   String receiverName, String receiverPhone, String receiverAddress,
                   String packageType, double weight) {
        this.packageNumber = packageNumber;
        this.senderName = senderName;
        this.senderPhone = senderPhone;
        this.receiverName = receiverName;
        this.receiverPhone = receiverPhone;
        this.receiverAddress = receiverAddress;
        this.packageType = packageType;
        this.weight = weight;
        this.createTime = LocalDateTime.now();
        this.signed = false;
    }

    public String getPackageNumber() {
        return packageNumber;
    }

    public void setPackageNumber(String packageNumber) {
        this.packageNumber = packageNumber;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getSenderPhone() {
        return senderPhone;
    }

    public void setSenderPhone(String senderPhone) {
        this.senderPhone = senderPhone;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getReceiverPhone() {
        return receiverPhone;
    }

    public void setReceiverPhone(String receiverPhone) {
        this.receiverPhone = receiverPhone;
    }

    public String getReceiverAddress() {
        return receiverAddress;
    }

    public void setReceiverAddress(String receiverAddress) {
        this.receiverAddress = receiverAddress;
    }

    public String getPackageType() {
        return packageType;
    }

    public void setPackageType(String packageType) {
        this.packageType = packageType;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public boolean isSigned() {
        return signed;
    }

    public void setSigned(boolean signed) {
        this.signed = signed;
    }

    public LocalDateTime getSignTime() {
        return signTime;
    }

    public void setSignTime(LocalDateTime signTime) {
        this.signTime = signTime;
    }

    public String getSignPerson() {
        return signPerson;
    }

    public void setSignPerson(String signPerson) {
        this.signPerson = signPerson;
    }

    public void signPackage(String signPerson) {
        this.signed = true;
        this.signTime = LocalDateTime.now();
        this.signPerson = signPerson;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        StringBuilder sb = new StringBuilder();
        sb.append("包裹单号: ").append(packageNumber).append("\n");
        sb.append("寄件人: ").append(senderName).append(" (电话: ").append(senderPhone).append(")\n");
        sb.append("收件人: ").append(receiverName).append(" (电话: ").append(receiverPhone).append(")\n");
        sb.append("收件地址: ").append(receiverAddress).append("\n");
        sb.append("包裹类型: ").append(packageType).append(" | 重量: ").append(weight).append("kg\n");
        sb.append("录入时间: ").append(createTime.format(formatter)).append("\n");
        sb.append("签收状态: ").append(signed ? "已签收" : "未签收");
        if (signed && signTime != null) {
            sb.append(" | 签收时间: ").append(signTime.format(formatter));
            if (signPerson != null && !signPerson.isEmpty()) {
                sb.append(" | 签收人: ").append(signPerson);
            }
        }
        return sb.toString();
    }

    public String toCSVString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String signTimeStr = signTime != null ? signTime.format(formatter) : "";
        return String.format("%s,%s,%s,%s,%s,%s,%s,%.2f,%s,%s,%s,%s",
                packageNumber, senderName, senderPhone, receiverName, receiverPhone,
                receiverAddress, packageType, weight, createTime.format(formatter),
                signed ? "是" : "否", signTimeStr, signPerson != null ? signPerson : "");
    }
}
