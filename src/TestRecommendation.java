public class TestRecommendation {

    public static void main(String[] args) {
        mengujiFilterSemesterDanKelulusan();
        mengujiPrasyaratBelumLulus();
        mengujiInputSemesterTidakValid();
        System.out.println("Semua pengujian rekomendasi berhasil.");
    }

    private static void mengujiFilterSemesterDanKelulusan() {
        Graph graph = new Graph();
        MataKuliah ganjil = tambahMK(graph, "GJ", "MK Ganjil", "Ganjil");
        tambahMK(graph, "GP", "MK Genap", "Genap");
        MataKuliah keduanya = tambahMK(
            graph, "KD", "MK Keduanya", "Keduanya"
        );
        MataKuliah sudahLulus =
            tambahMK(graph, "LL", "MK Lulus", "Ganjil");
        sudahLulus.setLulus(true);

        RecommendationEngine engine = new RecommendationEngine();
        SinglyLinkedList<MataKuliah> hasil =
            engine.getBisaDiambil(graph, "ganjil");

        pastikan(hasil.size() == 2, "Jumlah MK yang bisa diambil");
        pastikan(hasil.get(0) == ganjil, "MK penawaran ganjil");
        pastikan(hasil.get(1) == keduanya, "MK penawaran keduanya");
        hasil = engine.getBisaDiambil(graph, "Genap");
        pastikan(hasil.size() == 2, "Jumlah MK semester genap");
        pastikan("GP".equals(hasil.get(0).getKode()),
            "MK penawaran genap");
        pastikan(hasil.get(1) == keduanya, "MK keduanya pada semester genap");
    }

    private static void mengujiPrasyaratBelumLulus() {
        Graph graph = new Graph();
        MataKuliah p1 = tambahMK(graph, "P1", "Prasyarat 1", "Ganjil");
        MataKuliah p2 = tambahMK(graph, "P2", "Prasyarat 2", "Ganjil");
        MataKuliah tujuan =
            tambahMK(graph, "TU", "Mata Kuliah Tujuan", "Ganjil");
        tambahMK(graph, "TP", "Tanpa Prasyarat", "Ganjil");

        pastikan(graph.tambahPrasyarat("P1", "TU"), "Relasi P1 -> TU");
        pastikan(graph.tambahPrasyarat("P2", "TU"), "Relasi P2 -> TU");
        p1.setLulus(true);

        RecommendationEngine engine = new RecommendationEngine();
        SinglyLinkedList<MataKuliah> belumLulus =
            engine.getPrasyaratBelumLulus(tujuan);
        SinglyLinkedList<MataKuliah> bisaDiambil =
            engine.getBisaDiambil(graph, "Ganjil");
        SinglyLinkedList<MataKuliah> belumBisaDiambil =
            engine.getBelumBisaDiambil(graph, "Ganjil");

        pastikan(belumLulus.size() == 1, "Prasyarat yang belum lulus");
        pastikan(belumLulus.get(0) == p2, "Prasyarat P2 belum lulus");
        pastikan(bisaDiambil.size() == 2, "MK tanpa prasyarat dan P1");
        pastikan(belumBisaDiambil.size() == 1, "MK terblokir");
        pastikan(belumBisaDiambil.get(0) == tujuan, "MK tujuan terblokir");
    }

    private static void mengujiInputSemesterTidakValid() {
        RecommendationEngine engine = new RecommendationEngine();
        boolean ditolak = false;

        try {
            engine.getBisaDiambil(new Graph(), "musim panas");
        } catch (IllegalArgumentException e) {
            ditolak = true;
        }

        pastikan(ditolak, "Input semester tidak valid harus ditolak");
    }

    private static MataKuliah tambahMK(
        Graph graph,
        String kode,
        String nama,
        String penawaran
    ) {
        MataKuliah mk = new MataKuliah(kode, nama, 3, 1, penawaran);
        pastikan(graph.tambahMK(mk), "Menambahkan MK " + kode);
        return mk;
    }

    private static void pastikan(boolean kondisi, String pesan) {
        if (!kondisi) {
            throw new AssertionError("Pengujian gagal: " + pesan);
        }
    }
}
