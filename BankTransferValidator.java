
package com.juaracoding;

import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BankTransferValidator {

    // 1. Data transaksi
    private static final String[] rawTransfers = {
            "TRX: FT20261008-882190 | Waktu: 2026-10-08 09:15:30 | Rek Asal: 5210984122 (Budi Santoso) | Rek Tujuan: BCA-8830192841 (Siti Rahma) | Nominal: Rp 2.500.000,00 | Tipe: BI-FAST | Status: SUCCESS",
            "TRX: FT20261008-882191 | Waktu: 2026-10-08 11:20:10 | Rek Asal: 5210984122 (Budi Santoso) | Rek Tujuan: MANDIRI-1200098124 (Toko Komputer) | Nominal: Rp 14.750.000,00 | Tipe: REALTIME_ONLINE | Status: SUCCESS",
            "TRX: FT20261008-882192 | Waktu: 2026-10-08 14:45:00 | Rek Asal: 5210984122 (Budi Santoso) | Rek Tujuan: BRI-0209182391 (Andi Wijaya) | Nominal: Rp 500.000,00 | Tipe: BI-FAST | Status: SUCCESS",
            "TRX: FT20261008-882193 | Waktu: 2026-10-08 20:10:45 | Rek Asal: 5210984122 (Budi Santoso) | Rek Tujuan: BNI-9910293841 (Rina Amelia) | Nominal: Rp 50.000.000,00 | Tipe: RTGS | Status: SUCCESS"
    };

    // 2. Regex patterns
    private static final Pattern TRX_PATTERN = Pattern.compile("FT\\d{8}-\\d{6}");

    private static final Pattern TIME_PATTERN = Pattern.compile("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}");

    private static final Pattern DESTINATION_PATTERN = Pattern.compile("Rek Tujuan: ([A-Z]+-\\d+) \\(([^)]+)\\)");

    private static final Pattern AMOUNT_PATTERN = Pattern.compile("Nominal: (Rp [\\d.]+,\\d{2})");

    private static final Pattern TYPE_PATTERN = Pattern.compile("Tipe: (BI-FAST|REALTIME_ONLINE|RTGS)");

    // 3. Format tanggal dan nominal
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final DecimalFormat RUPIAH_FORMAT = new DecimalFormat("#,##0.00");

    // 4. Method untuk mengambil data berdasarkan Regex
    private static String extract(String data, Pattern pattern, int group) {
        Matcher matcher = pattern.matcher(data);

        if (matcher.find()) {
            return matcher.group(group);
        }

        throw new IllegalArgumentException(
                "Data tidak ditemukan: " + pattern.pattern());
    }

    public static void main(String[] args) {

        System.out.println("==============================================");
        System.out.println("       BANK TRANSFER VALIDATOR");
        System.out.println("       JUARACODING SQA WEEKEND PROJECT");
        System.out.println("==============================================");

        // 5. Variabel rekapitulasi
        double totalTransfer = 0;
        double totalAdminFee = 0;
        double grandTotalDebit = 0;

        LocalTime startTime = LocalTime.of(8, 0);
        LocalTime cutoffTime = LocalTime.of(15, 0);

        // 6. Header laporan
        System.out.println("\n================ TRANSACTION REPORT ================");

        System.out.printf(
                "%-23s %-20s %-22s %-16s %-16s %-12s %-15s %-30s%n",
                "TRANSACTION ID",
                "TIME",
                "DESTINATION",
                "RECIPIENT",
                "AMOUNT (Rp)",
                "TYPE",
                "ADMIN (Rp)",
                "SETTLEMENT STATUS");

        System.out.println(
                "-----------------------------------------------------------------------------------------------------------------------------");

        // 7. Single processing loop
        for (String rawData : rawTransfers) {

            // Ekstraksi data
            String transactionCode = extract(rawData, TRX_PATTERN, 0);

            String transactionTime = extract(rawData, TIME_PATTERN, 0);

            String destinationAccount = extract(rawData, DESTINATION_PATTERN, 1);

            String recipientName = extract(rawData, DESTINATION_PATTERN, 2);

            String transferAmount = extract(rawData, AMOUNT_PATTERN, 1);

            String transferType = extract(rawData, TYPE_PATTERN, 1);

            // Konversi nominal
            String cleanAmount = transferAmount
                    .replace("Rp", "")
                    .replace(".", "")
                    .replace(",", ".")
                    .trim();

            double amount = Double.parseDouble(cleanAmount);

            // Perhitungan biaya admin
            double adminFee = 0;

            if (transferType.equals("BI-FAST")) {
                adminFee = 2500;
            } else if (transferType.equals("REALTIME_ONLINE")) {
                adminFee = 6500;
            } else if (transferType.equals("RTGS")) {
                adminFee = 30000;
            }

            // Perhitungan total debit
            double totalDebit = amount + adminFee;

            // Validasi waktu RTGS
            String settlementStatus = "NOT_APPLICABLE";

            if (transferType.equals("RTGS")) {

                LocalDateTime dateTime = LocalDateTime.parse(transactionTime, DATE_FORMAT);

                LocalTime transactionLocalTime = dateTime.toLocalTime();

                if (!transactionLocalTime.isBefore(startTime)
                        && !transactionLocalTime.isAfter(cutoffTime)) {

                    settlementStatus = "SAME_DAY_SETTLED";

                } else if (transactionLocalTime.isAfter(cutoffTime)) {

                    settlementStatus = "PENDING_NEXT_DAY_SETTLEMENT";

                } else {

                    settlementStatus = "OUTSIDE_RTGS_WINDOW";
                }
            }

            // Menampilkan laporan transaksi
            System.out.printf(
                    "%-23s %-20s %-22s %-16s %-16s %-12s %-15s %-30s%n",
                    transactionCode,
                    transactionTime,
                    destinationAccount,
                    recipientName,
                    RUPIAH_FORMAT.format(amount),
                    transferType,
                    RUPIAH_FORMAT.format(adminFee),
                    settlementStatus);

            // Akumulasi total
            totalTransfer += amount;
            totalAdminFee += adminFee;
            grandTotalDebit += totalDebit;
        }

        // 8. Rekapitulasi akhir
        System.out.println("\n================ TRANSACTION SUMMARY ================");

        System.out.println(
                "TOTAL TRANSFER       : Rp" +
                        RUPIAH_FORMAT.format(totalTransfer));

        System.out.println(
                "TOTAL BIAYA ADMIN    : Rp" +
                        RUPIAH_FORMAT.format(totalAdminFee));

        System.out.println(
                "GRAND TOTAL DEBIT    : Rp" +
                        RUPIAH_FORMAT.format(grandTotalDebit));
    }
}
