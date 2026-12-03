public class RecommendationEngine {

    public SinglyLinkedList<MataKuliah> getBisaDiambil(
        Graph graph,
        String semesterBerikutnya
    ) {
        String semester = normalisasiSemester(semesterBerikutnya);
        SinglyLinkedList<MataKuliah> hasil =
            new SinglyLinkedList<>();
        Node<MataKuliah> current = graph.getDaftarMK().getHead();

        while (current != null) {
            MataKuliah mk = current.getData();

            if (!mk.isLulus()
                && ditawarkanPada(mk, semester)
                && getPrasyaratBelumLulus(mk).isEmpty()) {
                hasil.addLast(mk);
            }

            current = current.getNext();
        }

        return hasil;
    }

    public SinglyLinkedList<MataKuliah> getBelumBisaDiambil(
        Graph graph,
        String semesterBerikutnya
    ) {
        String semester = normalisasiSemester(semesterBerikutnya);
        SinglyLinkedList<MataKuliah> hasil =
            new SinglyLinkedList<>();
        Node<MataKuliah> current = graph.getDaftarMK().getHead();

        while (current != null) {
            MataKuliah mk = current.getData();

            if (!mk.isLulus()
                && ditawarkanPada(mk, semester)
                && !getPrasyaratBelumLulus(mk).isEmpty()) {
                hasil.addLast(mk);
            }

            current = current.getNext();
        }

        return hasil;
    }

    public SinglyLinkedList<MataKuliah> getPrasyaratBelumLulus(
        MataKuliah mk
    ) {
        SinglyLinkedList<MataKuliah> belumLulus =
            new SinglyLinkedList<>();
        Node<MataKuliah> current =
            mk.getDaftarPrasyarat().getHead();

        while (current != null) {
            MataKuliah prasyarat = current.getData();

            if (!prasyarat.isLulus()) {
                belumLulus.addLast(prasyarat);
            }

            current = current.getNext();
        }

        return belumLulus;
    }

    public void tampilkanRekomendasi(
        Graph graph,
        String semesterBerikutnya
    ) {
        String semester = normalisasiSemester(semesterBerikutnya);
        SinglyLinkedList<MataKuliah> bisaDiambil =
            getBisaDiambil(graph, semester);
        SinglyLinkedList<MataKuliah> belumBisaDiambil =
            getBelumBisaDiambil(graph, semester);

        System.out.println("Daftar MK yang bisa diambil:");
        Node<MataKuliah> current = bisaDiambil.getHead();
        int nomor = 1;

        while (current != null) {
            MataKuliah mk = current.getData();
            System.out.printf(
                "%2d. %-5s %-32s %d SKS%n",
                nomor,
                mk.getKode(),
                mk.getNama(),
                mk.getSks()
            );
            nomor++;
            current = current.getNext();
        }

        System.out.println();
        System.out.println(
            "Daftar MK yang belum bisa diambil semester depan:"
        );
        current = belumBisaDiambil.getHead();

        while (current != null) {
            MataKuliah mk = current.getData();
            System.out.print(mk.getKode() + ": belum lulus ");
            tampilkanKodePrasyaratBelumLulus(mk);
            current = current.getNext();
        }
    }

    private void tampilkanKodePrasyaratBelumLulus(
        MataKuliah mk
    ) {
        SinglyLinkedList<MataKuliah> belumLulus =
            getPrasyaratBelumLulus(mk);
        Node<MataKuliah> current = belumLulus.getHead();
        boolean pertama = true;

        while (current != null) {
            if (!pertama) {
                System.out.print(", ");
            }
            System.out.print(current.getData().getKode());
            pertama = false;
            current = current.getNext();
        }

        System.out.println();
    }

    private boolean ditawarkanPada(
        MataKuliah mk,
        String semester
    ) {
        String penawaran = mk.getPenawaran();

        if (penawaran == null) {
            throw new IllegalArgumentException(
                "Penawaran mata kuliah " + mk.getKode()
                + " tidak boleh kosong."
            );
        }

        String nilai = penawaran.trim();
        return nilai.equalsIgnoreCase("Keduanya")
            || nilai.equalsIgnoreCase("Ganjil/Genap")
            || nilai.equalsIgnoreCase(semester);
    }

    private String normalisasiSemester(String semester) {
        if (semester == null) {
            throw new IllegalArgumentException(
                "Semester berikutnya harus diisi Ganjil atau Genap."
            );
        }

        String nilai = semester.trim();
        if (nilai.equalsIgnoreCase("Ganjil")) {
            return "Ganjil";
        }
        if (nilai.equalsIgnoreCase("Genap")) {
            return "Genap";
        }

        throw new IllegalArgumentException(
            "Semester berikutnya harus Ganjil atau Genap."
        );
    }
}
