<template>
  <div>
    <h2>Upravljanje knjigama</h2>

    <p v-if="errorMessage">{{ errorMessage }}</p>
    <p v-if="successMessage">{{ successMessage }}</p>

    <form @submit.prevent="searchBooks">
      <input
        v-model.trim="searchTerm"
        placeholder="Pretrazi po naslovu ili autoru"
      />
      <button type="submit">Pretrazi</button>
      <button v-if="searchTerm" type="button" @click="clearSearch">
        Ocisti
      </button>
    </form>

    <p v-if="isLoading">Ucitavanje knjiga...</p>

    <table v-else-if="books.length">
      <thead>
        <tr>
          <th>Naslov</th>
          <th>Autor</th>
          <th>Godina izdanja</th>
          <th>Zanr</th>
          <th>Dostupno kopija</th>
          <th>Akcije</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="book in books" :key="book.id">
          <td>{{ book.naslov }}</td>
          <td>{{ book.autor }}</td>
          <td>{{ book.godinaIzdanja }}</td>
          <td>{{ getGenreName(book.zanrId) }}</td>
          <td>{{ book.dostupnoKopija }}</td>
          <td>
            <router-link
              v-if="isLibrarianRoute"
              :to="`/knjiznicar/books/${book.id}`"
            >
              Pregled
            </router-link>
            <button type="button" @click="editBook(book)">Uredi</button>
            <button type="button" @click="deleteBook(book)">Obrisi</button>
          </td>
        </tr>
      </tbody>
    </table>

    <p v-else>Trenutno nema knjiga.</p>

    <h3>{{ isEditing ? "Uredi knjigu" : "Dodaj knjigu" }}</h3>
    <form @submit.prevent="saveBook">
      <label>
        Naslov
        <input v-model.trim="bookForm.naslov" />
      </label>

      <label>
        Autor
        <input v-model.trim="bookForm.autor" />
      </label>

      <label>
        Godina izdanja
        <input v-model.number="bookForm.godinaIzdanja" type="number" min="1" />
      </label>

      <label>
        Broj dostupnih kopija
        <input v-model.number="bookForm.dostupnoKopija" type="number" min="0" />
      </label>

      <label>
        Zanr
        <select v-model="bookForm.zanrId">
          <option disabled value="">Odaberi zanr</option>
          <option v-for="genre in genres" :key="genre.id" :value="genre.id">
            {{ genre.naziv }}
          </option>
        </select>
      </label>

      <button type="submit" :disabled="isSaving">
        {{ isEditing ? "Spremi izmjenu" : "Dodaj" }}
      </button>
      <button v-if="isEditing" type="button" @click="cancelEdit">
        Odustani
      </button>
    </form>
  </div>
</template>

<script>
const emptyBookForm = () => ({
  naslov: "",
  autor: "",
  godinaIzdanja: null,
  dostupnoKopija: null,
  zanrId: "",
});

export default {
  data() {
    return {
      books: [],
      genres: [],
      bookForm: emptyBookForm(),
      editingBookId: null,
      isLoading: false,
      isSaving: false,
      errorMessage: "",
      successMessage: "",
      searchTerm: "",
    };
  },
  computed: {
    isEditing() {
      return this.editingBookId !== null;
    },
    maxPublicationYear() {
      return new Date().getFullYear() + 1;
    },
    isLibrarianRoute() {
      return this.$route.path.startsWith("/knjiznicar");
    },
  },
  methods: {
    async fetchBooks() {
      this.isLoading = true;
      this.errorMessage = "";

      try {
        const { data } = await this.$http.get("/knjige");
        this.books = data;
      } catch {
        this.errorMessage = "Nije moguce dohvatiti knjige.";
      } finally {
        this.isLoading = false;
      }
    },
    async searchBooks() {
      this.isLoading = true;
      this.errorMessage = "";

      try {
        if (!this.searchTerm) {
          await this.fetchBooks();
          return;
        }

        const { data } = await this.$http.get("/knjige/pretraga", {
          params: {
            search: this.searchTerm,
          },
        });
        this.books = data;
      } catch {
        this.errorMessage = "Nije moguce pretraziti knjige.";
      } finally {
        this.isLoading = false;
      }
    },
    async clearSearch() {
      this.searchTerm = "";
      await this.fetchBooks();
    },
    async fetchGenres() {
      try {
        const { data } = await this.$http.get("/zanrovi");
        this.genres = data;
      } catch {
        this.errorMessage = "Nije moguce dohvatiti zanrove za odabir.";
      }
    },
    async saveBook() {
      this.errorMessage = "";
      this.successMessage = "";

      if (!this.isFormValid()) {
        return;
      }

      const payload = {
        naslov: this.bookForm.naslov,
        autor: this.bookForm.autor,
        godinaIzdanja: Number(this.bookForm.godinaIzdanja),
        dostupnoKopija: Number(this.bookForm.dostupnoKopija),
        zanrId: {
          id: this.bookForm.zanrId,
        },
      };

      this.isSaving = true;

      try {
        if (this.isEditing) {
          await this.$http.put(`/knjige/${this.editingBookId}`, payload);
          this.successMessage = "Knjiga je uspjesno izmijenjena.";
        } else {
          await this.$http.post("/knjige", payload);
          this.successMessage = "Knjiga je uspjesno dodana.";
        }

        this.resetForm();
        await this.fetchBooks();
      } catch {
        this.errorMessage = this.isEditing
          ? "Nije moguce izmijeniti knjigu."
          : "Nije moguce dodati knjigu.";
      } finally {
        this.isSaving = false;
      }
    },
    editBook(book) {
      this.errorMessage = "";
      this.successMessage = "";
      this.editingBookId = book.id;
      this.bookForm = {
        naslov: book.naslov,
        autor: book.autor,
        godinaIzdanja: Number(book.godinaIzdanja),
        dostupnoKopija: Number(book.dostupnoKopija),
        zanrId: book.zanrId ? book.zanrId.id : "",
      };
    },
    cancelEdit() {
      this.resetForm();
    },
    async deleteBook(book) {
      this.errorMessage = "";
      this.successMessage = "";

      if (!window.confirm(`Zelite li obrisati knjigu "${book.naslov}"?`)) {
        return;
      }

      try {
        await this.$http.delete(`/knjige/${book.id}`);
        this.successMessage = "Knjiga je uspjesno obrisana.";
        if (this.editingBookId === book.id) {
          this.resetForm();
        }
        await this.fetchBooks();
      } catch {
        this.errorMessage =
          "Nije moguce obrisati knjigu. Provjerite je li povezana s rezervacijama ili posudbama.";
      }
    },
    isFormValid() {
      if (!this.bookForm.naslov) {
        this.errorMessage = "Naslov je obavezan.";
        return false;
      }

      if (!this.bookForm.autor) {
        this.errorMessage = "Autor je obavezan.";
        return false;
      }

      if (!this.isPositiveInteger(this.bookForm.godinaIzdanja)) {
        this.errorMessage =
          "Godina izdanja mora biti pozitivna cijela vrijednost.";
        return false;
      }

      if (Number(this.bookForm.godinaIzdanja) > this.maxPublicationYear) {
        this.errorMessage = "Godina izdanja nije razumna.";
        return false;
      }

      if (!this.isNonNegativeInteger(this.bookForm.dostupnoKopija)) {
        this.errorMessage =
          "Broj dostupnih kopija mora biti cijeli broj 0 ili veci.";
        return false;
      }

      if (!this.bookForm.zanrId) {
        this.errorMessage = "Zanr je obavezan.";
        return false;
      }

      return true;
    },
    isPositiveInteger(value) {
      const numberValue = Number(value);
      return Number.isInteger(numberValue) && numberValue > 0;
    },
    isNonNegativeInteger(value) {
      const numberValue = Number(value);
      return Number.isInteger(numberValue) && numberValue >= 0;
    },
    getGenreName(genre) {
      if (!genre) {
        return "Bez zanra";
      }

      if (genre.naziv) {
        return genre.naziv;
      }

      const matchingGenre = this.genres.find((item) => item.id === genre.id);
      return matchingGenre ? matchingGenre.naziv : "Nepoznat zanr";
    },
    resetForm() {
      this.editingBookId = null;
      this.bookForm = emptyBookForm();
    },
  },
  async created() {
    await this.fetchGenres();
    await this.fetchBooks();
  },
};
</script>
