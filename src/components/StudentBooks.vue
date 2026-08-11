<template>
  <div class="content-stack">
    <header class="page-header">
      <h3>Knjige</h3>
      <p>Pretražite katalog i otvorite karticu knjige za rezervaciju.</p>
    </header>

    <p v-if="errorMessage" class="message message-error">{{ errorMessage }}</p>

    <section class="data-panel">
      <div class="panel-header">
        <div>
          <h3>Katalog knjiga</h3>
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
                  {{ book.dostupnoKopija > 0 ? "Dostupno" : "Nedostupno" }}
                </span>
              </td>
              <td>
                <router-link
                  class="action-link"
                  :to="`/student/books/${book.id}`"
                >
                  Pregled
                </router-link>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <p v-else class="message-empty">Trenutno nema knjiga.</p>
    </section>
  </div>
</template>

<script>
export default {
  name: "StudentBooks",
  data() {
    return {
      books: [],
      searchTerm: "",
      isLoading: false,
      errorMessage: "",
    };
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
    getGenreName(genre) {
      return genre && genre.naziv ? genre.naziv : "Bez žanra";
    },
  },
  created() {
    this.fetchBooks();
  },
};
</script>
