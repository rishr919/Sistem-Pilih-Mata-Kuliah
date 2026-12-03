import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Graph graph = new Graph();

        try {
            muatMatakuliah(graph);
            muatPrasyarat(graph);

            String namaFileMahasiswa;
            if (args.length > 0) {
                namaFileMahasiswa = args[0].trim();
            } else {
                Scanner input = new Scanner(System.in);
                System.out.print(
                    "Masukkan nama file mahasiswa (.txt): "
                );
                namaFileMahasiswa = input.nextLine().trim();
                input.close();
            }

            if (namaFileMahasiswa.isEmpty()) {
                throw new IllegalArgumentException(
                    "Nama file mahasiswa tidak boleh kosong."
                );
            }

            File fileMahasiswa = cariFileMahasiswa(namaFileMahasiswa);

            try (BufferedReader mahasiswa =
                     new BufferedReader(new FileReader(fileMahasiswa))) {
                String semesterBerikutnya =
                    bacaSemesterMahasiswa(mahasiswa);
                String[] kodeLulus =
                    bacaMkLulus(mahasiswa);

                tandaiMatakuliahLulus(
                    graph,
                    kodeLulus
                );

                RecommendationEngine engine =
                    new RecommendationEngine();
                engine.tampilkanRekomendasi(
                    graph,
                    semesterBerikutnya
                );
            }
        } catch (IOException e) {
            System.err.println(
                "Gagal membaca berkas: " + e.getMessage()
            );
        } catch (NumberFormatException e) {
            System.err.println(
                "Format angka pada berkas data tidak valid: "
                + e.getMessage()
            );
        } catch (IllegalArgumentException e) {
            System.err.println(
                "Data tidak valid: " + e.getMessage()
            );
        }
    }

    private static void muatMatakuliah(Graph graph)
        throws IOException {
        try (BufferedReader reader = new BufferedReader(
            new FileReader(lokasiData("matakuliah.csv"))
        )) {
            reader.readLine();
            String baris;

            while ((baris = reader.readLine()) != null) {
                if (baris.trim().isEmpty()) {
                    continue;
                }

                String[] data = baris.split(";", -1);
                if (data.length != 5) {
                    throw new IllegalArgumentException(
                        "Baris matakuliah.csv harus memiliki 5 kolom."
                    );
                }

                String kode = data[0].trim();
                String nama = data[1].trim();
                int sks = Integer.parseInt(data[2].trim());
                int semester = Integer.parseInt(data[3].trim());
                String penawaran = data[4].trim();

                graph.tambahMK(new MataKuliah(
                    kode,
                    nama,
                    sks,
                    semester,
                    penawaran
                ));
            }
        }
    }

    private static void muatPrasyarat(Graph graph)
        throws IOException {
        try (BufferedReader reader = new BufferedReader(
            new FileReader(lokasiData("prasyarat.csv"))
        )) {
            reader.readLine();
            String baris;

            while ((baris = reader.readLine()) != null) {
                if (baris.trim().isEmpty()) {
                    continue;
                }

                String[] data = baris.split(";", -1);
                if (data.length != 2) {
                    throw new IllegalArgumentException(
                        "Baris prasyarat.csv harus memiliki 2 kolom."
                    );
                }

                String kodePrasyarat = data[0].trim();
                String kodeTujuan = data[1].trim();

                if (!graph.tambahPrasyarat(
                    kodePrasyarat,
                    kodeTujuan
                )) {
                    throw new IllegalArgumentException(
                        "Relasi prasyarat tidak valid: "
                        + kodePrasyarat + " -> " + kodeTujuan
                    );
                }
            }
        }
    }

    private static File cariFileMahasiswa(String namaFile) {
        File langsung = new File(namaFile);
        if (langsung.isFile()) {
            return langsung;
        }

        File dalamFolderData = lokasiData(namaFile);
        if (dalamFolderData.isFile()) {
            return dalamFolderData;
        }

        throw new IllegalArgumentException(
            "Berkas mahasiswa tidak ditemukan: " + namaFile
        );
    }

    private static File lokasiData(String namaFile) {
        File langsung = new File("data", namaFile);
        if (langsung.isFile()) {
            return langsung;
        }

        File cwdParent = new File(
            "..",
            "data"
        );
        return new File(cwdParent, namaFile);
    }

    private static void tandaiMatakuliahLulus(
        Graph graph,
        String[] kodeLulus
    ) {
        for (String kode : kodeLulus) {
            String kodeBersih = kode.trim();
            if (kodeBersih.isEmpty()) {
                continue;
            }

            MataKuliah mk = graph.cariMK(kodeBersih);
            if (mk == null) {
                throw new IllegalArgumentException(
                    "Kode mata kuliah lulus tidak ditemukan: "
                    + kodeBersih
                );
            }
            mk.setLulus(true);
        }
    }

    public static String bacaSemesterMahasiswa(
        BufferedReader input
    ) throws IOException {
        String baris = input.readLine();
        if (baris == null) {
            throw new IllegalArgumentException(
                "Berkas mahasiswa tidak memiliki baris semester."
            );
        }

        String[] data = baris.split("=", 2);
        if (data.length != 2
            || !data[0].trim().equalsIgnoreCase(
                "semester_berikutnya"
            )) {
            throw new IllegalArgumentException(
                "Format baris semester harus "
                + "semester_berikutnya=ganjil/genap."
            );
        }

        return data[1].trim();
    }

    public static String[] bacaMkLulus(
        BufferedReader input
    ) throws IOException {
        String baris = input.readLine();
        if (baris == null) {
            throw new IllegalArgumentException(
                "Berkas mahasiswa tidak memiliki daftar kelulusan."
            );
        }

        String[] data = baris.split("=", 2);
        if (data.length != 2
            || !data[0].trim().equalsIgnoreCase("lulus")) {
            throw new IllegalArgumentException(
                "Format baris kelulusan harus lulus=kode1,kode2."
            );
        }

        return data[1].split(",", -1);
    }
}
