public class Graph {

    // Menyimpan seluruh vertex mata kuliah
    private SinglyLinkedList<MataKuliah> daftarMK;


    // Constructor
    public Graph() {
        daftarMK = new SinglyLinkedList<>();
    }


    // Menambahkan mata kuliah ke dalam Graph
    public boolean tambahMK(MataKuliah mk) {

        if (mk == null) {
            return false;
        }

        // Memeriksa apakah kode sudah ada
        if (cariMK(mk.getKode()) != null) {
            return false;
        }

        daftarMK.addLast(mk);

        return true;
    }


    // Mencari mata kuliah berdasarkan kode
    public MataKuliah cariMK(String kode) {

        if (kode == null) {
            return null;
        }

        Node<MataKuliah> current = daftarMK.getHead();

        while (current != null) {

            MataKuliah mk = current.getData();

            if (mk.getKode().equalsIgnoreCase(kode.trim())) {
                return mk;
            }

            current = current.getNext();
        }

        return null;
    }


    // Menambahkan relasi prasyarat
    public boolean tambahPrasyarat(String kodePrasyarat, String kodeTujuan) {

        // Mencari kedua mata kuliah
        MataKuliah prasyarat = cariMK(kodePrasyarat);
        MataKuliah tujuan = cariMK(kodeTujuan);

        // Memastikan keduanya ditemukan
        if (prasyarat == null || tujuan == null) {
            return false;
        }

        // Tidak boleh menjadi prasyarat bagi diri sendiri
        if (prasyarat == tujuan) {
            return false;
        }

        // Memeriksa apakah relasi sudah ada
        Node<MataKuliah> current = tujuan.getDaftarPrasyarat().getHead();

        while (current != null) {

            if (current.getData() == prasyarat) {
                return false;
            }

            current = current.getNext();
        }

        // Menambahkan prasyarat ke daftar tujuan
        tujuan.tambahPrasyarat(prasyarat);

        return true;
    }


    // Mengambil seluruh daftar mata kuliah
    public SinglyLinkedList<MataKuliah> getDaftarMK() {
        return daftarMK;
    }


    // Menampilkan seluruh mata kuliah
    public void tampilkanGraph() {

        Node<MataKuliah> current = daftarMK.getHead();

        while (current != null) {
            MataKuliah mk = current.getData();
            System.out.print(mk.getKode() + " -> ");
            mk.getDaftarPrasyarat().display();
            current = current.getNext();
        }
    }
}
