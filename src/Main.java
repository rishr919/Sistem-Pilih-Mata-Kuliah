import java.io.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Graph g = new Graph();
        Scanner input = new Scanner(System.in);
        System.out.print("Masukkan nama file: ");
        String namaFile = input.nextLine();

        try (BufferedReader matkul = new BufferedReader(new FileReader("data/matakuliah.csv"));
            BufferedReader prasyarat = new BufferedReader(new FileReader("data/prasyarat.csv"));
            BufferedReader m = new BufferedReader(new FileReader("data/" + namaFile));) {

                // Membaca semua MK
                String baca;
                matkul.readLine(); // baca header
                while ((baca = matkul.readLine())  != null) {
                    String[] data = baca.split(";");
                    String kode = data[0];
                    String Nama = data[1];
                    int sks = Integer.parseInt(data[2]);
                    int semester = Integer.parseInt(data[3]);
                    String periode = data[4];

                    MataKuliah mk = new MataKuliah(kode, Nama, sks, semester, periode);
                    g.tambahMK(mk);
                }
                matkul.close();

                // Mengatur prasyarat
                prasyarat.readLine(); // baca header
                while ((baca = prasyarat.readLine()) != null) {
                    String[] data = baca.split(";");
                    String kodePrasyarat = data[0];
                    String kodeMkTujuan = data[1];

                    g.tambahPrasyarat(kodePrasyarat, kodeMkTujuan);
                }
                prasyarat.close();

                //Mengambil informasi dari file mahasiswa
                String smtMhs = bacaSemesterMahasiswa(m);
                String[] mkLulusMhs = bacaMkLulus(m);
                m.close();
                
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
        input.close();
    }

    public static String bacaSemesterMahasiswa(BufferedReader input) throws Exception {
        //membaca semester berikut
        String baris = input.readLine();    
        String[] buang = baris.split("=");
        String semesterBerikut = buang[1];

        return semesterBerikut;
    }

    public static String[] bacaMkLulus(BufferedReader input) throws Exception {
        //ambil mk lulus
        String baris = input.readLine();
        String[] buang = baris.split("=");
        String totalMK = buang[1];
        String[] mkLulus = totalMK.split(",");

        return mkLulus;
    }
}
