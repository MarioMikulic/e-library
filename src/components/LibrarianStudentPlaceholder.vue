<template>
  <div>
    <h3>Kartica studenta</h3>

    <nav>
      <router-link to="/knjiznicar/students">Natrag na studente</router-link>
      <router-link to="/knjiznicar">Knjiznicarski dashboard</router-link>
    </nav>

    <p v-if="isLoadingStudent">Ucitavanje studenta...</p>
    <p v-if="errorMessage">{{ errorMessage }}</p>
    <p v-if="successMessage">{{ successMessage }}</p>

    <section v-if="student">
      <p><strong>Korisnicko ime:</strong> {{ student.korisnickoIme }}</p>
      <p><strong>Razina ovlasti:</strong> {{ student.razinaOvlasti }}</p>

      <p v-if="!isStudent">
        Odabrani korisnik nije student i ova kartica nije dostupna za njega.
      </p>
    </section>

    <template v-if="student && isStudent">
      <section>
        <h4>Aktivne rezervacije</h4>
        <p v-if="isLoadingReservations">Ucitavanje aktivnih rezervacija...</p>
        <ul v-else-if="activeReservations.length">
          <li v-for="reservation in activeReservations" :key="reservation.id">
            <p>
              <strong>{{ getBookTitle(reservation.knjigaId) }}</strong>
              <span> - {{ getBookAuthor(reservation.knjigaId) }}</span>
            </p>
            <p>
              Datum rezervacije: {{ formatDate(reservation.datumRezervacije) }}
            </p>
            <p>
              Datum preuzimanja:
              {{ formatDate(reservation.datumPreuzimanja) || "Nije preuzeta" }}
            </p>
            <button
              v-if="!reservation.datumPreuzimanja"
              type="button"
              :disabled="isConfirmingPickup"
              @click="confirmPickup(reservation)"
            >
              Potvrdi preuzimanje
            </button>
          </li>
        </ul>
        <p v-else>Nema aktivnih rezervacija.</p>
      </section>

      <section>
        <h4>Aktivne posudbe</h4>
        <p v-if="isLoadingLoans">Ucitavanje aktivnih posudbi...</p>
        <ul v-else-if="activeLoans.length">
          <li v-for="loan in activeLoans" :key="loan.id">
            <p>
              <strong>{{ getBookTitle(loan.knjigaId) }}</strong>
              <span> - {{ getBookAuthor(loan.knjigaId) }}</span>
            </p>
            <p>Datum posudbe: {{ formatDate(loan.datumPosudbe) }}</p>
            <p v-if="loan.datumVracanja">
              Datum vracanja: {{ formatDate(loan.datumVracanja) }}
            </p>
          </li>
        </ul>
        <p v-else>Nema aktivnih posudbi.</p>
      </section>
    </template>
  </div>
</template>

<script>
export default {
  name: "LibrarianStudentPlaceholder",
  data() {
    return {
      student: null,
      activeReservations: [],
      activeLoans: [],
      isLoadingStudent: false,
      isLoadingReservations: false,
      isLoadingLoans: false,
      isConfirmingPickup: false,
      errorMessage: "",
      successMessage: "",
    };
  },
  computed: {
    studentId() {
      return this.$route.params.id;
    },
    isStudent() {
      return this.student && this.student.razinaOvlasti === "Student";
    },
  },
  methods: {
    async loadStudentCard() {
      await this.fetchStudent();

      if (this.student && this.isStudent) {
        await Promise.all([
          this.fetchActiveReservations(),
          this.fetchActiveLoans(),
        ]);
      }
    },
    async fetchStudent() {
      this.isLoadingStudent = true;
      this.errorMessage = "";
      this.successMessage = "";
      this.student = null;

      try {
        const { data } = await this.$http.get(`/korisnici/${this.studentId}`);
        if (!data) {
          this.errorMessage = "Student nije pronadjen.";
          return;
        }

        this.student = data;
      } catch {
        this.errorMessage = "Nije moguce dohvatiti podatke o studentu.";
      } finally {
        this.isLoadingStudent = false;
      }
    },
    async fetchActiveReservations() {
      this.isLoadingReservations = true;

      try {
        const { data } = await this.$http.get(
          `/rezervacije/aktivne/korisnik/${this.studentId}`
        );
        this.activeReservations = data;
      } catch {
        this.errorMessage = "Nije moguce dohvatiti aktivne rezervacije.";
      } finally {
        this.isLoadingReservations = false;
      }
    },
    async fetchActiveLoans() {
      this.isLoadingLoans = true;

      try {
        const { data } = await this.$http.get(
          `/posudbe/aktivne/korisnik/${this.studentId}`
        );
        this.activeLoans = data;
      } catch {
        this.errorMessage = "Nije moguce dohvatiti aktivne posudbe.";
      } finally {
        this.isLoadingLoans = false;
      }
    },
    async confirmPickup(reservation) {
      this.errorMessage = "";
      this.successMessage = "";

      if (
        !window.confirm(
          `Potvrditi preuzimanje knjige "${this.getBookTitle(
            reservation.knjigaId
          )}"?`
        )
      ) {
        return;
      }

      this.isConfirmingPickup = true;

      try {
        await this.$http.post(`/rezervacije/${reservation.id}/preuzmi`);
        this.successMessage = "Preuzimanje je uspjesno potvrdjeno.";
        await Promise.all([
          this.fetchActiveReservations(),
          this.fetchActiveLoans(),
        ]);
      } catch {
        this.errorMessage = "Nije moguce potvrditi preuzimanje rezervacije.";
      } finally {
        this.isConfirmingPickup = false;
      }
    },
    getBookTitle(book) {
      return book && book.naslov ? book.naslov : "Nepoznata knjiga";
    },
    getBookAuthor(book) {
      return book && book.autor ? book.autor : "Nepoznat autor";
    },
    formatDate(value) {
      if (!value) {
        return "";
      }

      return new Date(value).toLocaleDateString("hr-HR");
    },
  },
  created() {
    this.loadStudentCard();
  },
  watch: {
    studentId() {
      this.loadStudentCard();
    },
  },
};
</script>
