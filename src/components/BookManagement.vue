<template>
  <div class="content-stack">
    <header class="page-header">
      <h2>Upravljanje knjigama</h2>
      <p>Pregledajte, pretražite i održavajte knjižni fond knjižnice.</p>
    </header>

    <p v-if="errorMessage" class="message message-error">{{ errorMessage }}</p>
    <p v-if="successMessage" class="message message-success">
      {{ successMessage }}
    </p>

    <section class="data-panel">
      <div class="panel-header">
        <div>
          <h3>Popis knjiga</h3>
          <p>Pretraga radi po naslovu i autoru.</p>
        </div>
      </div>

      <form class="toolbar" @submit.prevent="searchBooks">
        <input
          v-model.trim="searchTerm"
          placeholder="Pretraži po naslovu ili autoru"
          aria-label="Pretraži knjige"
        />
        <button type="submit">Pretraži</button>
        <button
          v-if="searchTerm"
          type="button"
          class="btn-secondary"
          @click="clearSearch"
        >
          Očisti
        </button>
      </form>

      <p v-if="isLoading" class="message-loading">Učitavanje knjiga...</p>

      <div v-else-if="books.length" class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Naslov</th>
              <th>Autor</th>
              <th>Godina izdanja</th>
              <th>Žanr</th>
              <th>Dostupno kopija</th>
              <th>Akcije</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="book in books" :key="book.id">
              <td>
                <strong>{{ book.naslov }}</strong>
              </td>
              <td>{{ book.autor }}</td>
              <td>{{ book.godinaIzdanja }}</td>
              <td>{{ getGenreName(book.zanrId) }}</td>
              <td>
                <span
                  class="badge"
                  :class="
                    book.dostupnoKopija > 0 ? 'badge-success' : 'badge-danger'
                  "
                >
                  {{ book.dostupnoKopija }}
                </span>
              </td>
              <td>
                <div class="row-actions">
                  <router-link
                    v-if="isLibrarianRoute"
                    class="action-link"
                    :to="`/knjiznicar/books/${book.id}`"
                  >
                    Pregled
                  </router-link>
                  <button
                    type="button"
                    class="btn-secondary"
                    @click="editBook(book)"
                  >
                    Uredi
                  </button>
                  <button
                    type="button"
                    class="btn-danger"
                    @click="deleteBook(book)"
                  >
                    Obriši
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <p v-else class="message-empty">Trenutno nema knjiga.</p>
    </section>

    <section class="form-panel">
      <div class="panel-header">
        <div>
          <h3>{{ isEditing ? "Uredi knjigu" : "Dodaj knjigu" }}</h3>
          <p v-if="isEditing">Uredite osnovne bibliografske podatke.</p>
          <p v-else>
            Unesite osnovne bibliografske podatke i broj dostupnih kopija.
          </p>
        </div>
      </div>

      <form @submit.prevent="saveBook">
        <div class="form-grid">
          <label class="form-field">
            <span>Naslov</span>
            <input v-model.trim="bookForm.naslov" />
          </label>

          <label class="form-field">
            <span>Autor</span>
            <input v-model.trim="bookForm.autor" />
          </label>

          <label class="form-field">
            <span>Godina izdanja</span>
            <input
              v-model.number="bookForm.godinaIzdanja"
              type="number"
              min="1"
            />
          </label>

          <label class="form-field">
            <span>Broj dostupnih kopija</span>
            <input
              v-model.number="bookForm.dostupnoKopija"
              type="number"
              min="0"
              :readonly="isEditing"
            />
            <small v-if="isEditing">
              Broj dostupnih primjeraka automatski se mijenja kroz rezervacije i
              povrate.
            </small>
          </label>

          <label class="form-field">
            <span>Žanr</span>
            <select v-model="bookForm.zanrId">
              <option disabled value="">Odaberi žanr</option>
              <option v-for="genre in genres" :key="genre.id" :value="genre.id">
                {{ genre.naziv }}
              </option>
            </select>
          </label>
        </div>

        <div class="form-actions">
          <button type="submit" :disabled="isSaving">
            {{ isEditing ? "Spremi izmjenu" : "Dodaj" }}
          </button>
          <button
            v-if="isEditing"
            type="button"
            class="btn-secondary"
            @click="cancelEdit"
          >
            Odustani
          </button>
        </div>
      </form>
    </section>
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
        this.errorMessage = "Nije moguće dohvatiti knjige.";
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
        this.errorMessage = "Nije moguće pretražiti knjige.";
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
        this.errorMessage = "Nije moguće dohvatiti žanrove za odabir.";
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
        zanrId: {
          id: this.bookForm.zanrId,
        },
      };

      this.isSaving = true;

      try {
        if (this.isEditing) {
          await this.$http.put(`/knjige/${this.editingBookId}`, payload);
          this.successMessage = "Knjiga je uspješno izmijenjena.";
        } else {
          await this.$http.post("/knjige", {
            ...payload,
            dostupnoKopija: Number(this.bookForm.dostupnoKopija),
          });
          this.successMessage = "Knjiga je uspješno dodana.";
        }

        this.resetForm();
        await this.fetchBooks();
      } catch {
        this.errorMessage = this.isEditing
          ? "Nije moguće izmijeniti knjigu."
          : "Nije moguće dodati knjigu.";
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

      if (!window.confirm(`Želite li obrisati knjigu "${book.naslov}"?`)) {
        return;
      }

      try {
        await this.$http.delete(`/knjige/${book.id}`);
        this.successMessage = "Knjiga je uspješno obrisana.";
        if (this.editingBookId === book.id) {
          this.resetForm();
        }
        await this.fetchBooks();
      } catch {
        this.errorMessage =
          "Nije moguće obrisati knjigu. Provjerite je li povezana s rezervacijama ili posudbama.";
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

      if (
        !this.isEditing &&
        !this.isNonNegativeInteger(this.bookForm.dostupnoKopija)
      ) {
        this.errorMessage =
          "Broj dostupnih kopija mora biti cijeli broj 0 ili veći.";
        return false;
      }

      if (!this.bookForm.zanrId) {
        this.errorMessage = "Žanr je obavezan.";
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
        return "Bez žanra";
      }

      if (genre.naziv) {
        return genre.naziv;
      }

      const matchingGenre = this.genres.find((item) => item.id === genre.id);
      return matchingGenre ? matchingGenre.naziv : "Nepoznat žanr";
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
