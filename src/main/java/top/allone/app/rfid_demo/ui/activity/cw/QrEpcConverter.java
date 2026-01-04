package top.allone.app.rfid_demo.ui.activity.cw;

public class QrEpcConverter {

    private static final int QR_LENGTH = 12;

    /**
     * 将二维码值转换为 EPC（十六进制字符串表示）
     * 例如: "Abc123XyZ789" → "41626331323358795A373839"
     */
    public static String qrToEpcHex(String qr) {
        if (qr == null || qr.length() != QR_LENGTH) {
            throw new IllegalArgumentException("二维码必须是长度为12的字符串");
        }
        if (!qr.matches("[0-9A-Za-z]+")) {
            throw new IllegalArgumentException("二维码只能包含字母和数字");
        }

        StringBuilder hexBuilder = new StringBuilder(QR_LENGTH * 2);
        for (char c : qr.toCharArray()) {
            hexBuilder.append(String.format("%02X", (int) c));
        }
        return hexBuilder.toString();
    }

    /**
     * 将 EPC（十六进制字符串表示）转换回二维码值
     * 例如: "41626331323358795A373839" → "Abc123XyZ789"
     */
    public static String epcHexToQr(String epcHex) {
        if (epcHex == null || epcHex.length() != QR_LENGTH * 2) {
            throw new IllegalArgumentException("EPC必须是长度为24的十六进制字符串");
        }
        if (!epcHex.matches("[0-9A-Fa-f]+")) {
            throw new IllegalArgumentException("EPC必须是合法的十六进制字符串");
        }

        StringBuilder qrBuilder = new StringBuilder(QR_LENGTH);
        for (int i = 0; i < epcHex.length(); i += 2) {
            String byteHex = epcHex.substring(i, i + 2);
            int ascii = Integer.parseInt(byteHex, 16);
            qrBuilder.append((char) ascii);
        }

        String qr = qrBuilder.toString();
        if (!qr.matches("[0-9A-Za-z]+")) {
            throw new IllegalArgumentException("解析得到的二维码包含非法字符");
        }
        return qr;
    }

    // ===== 示例用法 =====
    public static void main(String[] args) {
        String qr = "MWiuVv4yPwFX";
        String epc = qrToEpcHex(qr);
        System.out.println("二维码: " + qr);
        System.out.println("EPC(hex): " + epc);

        String decodedQr = epcHexToQr(epc);
        System.out.println("反解析二维码: " + decodedQr);
    }
}
