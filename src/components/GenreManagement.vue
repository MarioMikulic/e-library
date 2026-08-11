<template>
  <div class="content-stack">
    <header class="page-header">
      <h2>Upravljanje žanrovima</h2>
      <p>Dodajte i uredite žanrove koji se koriste pri unosu knjiga.</p>
    </header>

    <p v-if="errorMessage" class="message message-error">{{ errorMessage }}</p>
    <p v-if="successMessage" class="message message-success">
      {{ successMessage }}
    </p>

    <section class="data-panel">
      <div class="panel-header">
        <div>
          <h3>Popis žanrova</h3>
          <p>Žanrovi pomažu u organizaciji knjižnog fonda.</p>
        </div>
      </div>

      <p v-if="isLoading" class="message-loading">Učitavanje žanrova...</p>

      <div v-else-if="genres.length" class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Naziv</th>
              <th>Akcije</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="genre in genres" :key="genre.id">
              <td>
                <strong>{{ genre.naziv }}</strong>
              </td>
              <td>
                <div class="row-actions">
                  <button
                    type="button"
                    class="btn-secondary"
                    @click="editGenre(genre)"
                  >
                    Uredi
                  </button>
                  <button
                    type="button"
                    class="btn-danger"
                    @click="deleteGenre(genre.id)"
                  >
                    Obriši
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <p v-else class="message-empty">Trenutno nema žanrova.</p>
    </section>

    <section class="form-panel">
      <div class="panel-header">
        <div>
          <h3>{{ isEditing ? "Uredi žanr" : "Dodaj žanr" }}</h3>
          <p>Naziv žanra koristit će se u obrascu za knjige.</p>
        </div>
      </div>

      <form @submit.prevent="saveGenre">
        <label class="form-field">
          <span>Naziv žanra</span>
          <input v-model.trim="genreForm.naziv" placeholder="Naziv žanra" />
        </label>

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
export default {
  data() {
    return {
      genres: [],
      genreForm: {
        naziv: "",
      },
      editingGenreId: null,
      isLoading: false,
      isSaving: false,
      errorMessage: "",
      successMessage: "",
    };
  },
  computed: {
    isEditing() {
      return this.editingGenreId !== null;
    },
  },
  methods: {
    async fetchGenres() {
      this.isLoading = true;
      this.errorMessage = "";

      try {
        const { data } = await this.$http.get("/zanrovi");
        this.genres = data;
      } catch {
        this.errorMessage = "Nije moguće dohvatiti žanrove.";
      } finally {
        this.isLoading = false;
      }
    },
    async saveGenre() {
      this.errorMessage = "";
      this.successMessage = "";

      if (!this.genreForm.naziv) {
        this.errorMessage = "Naziv žanra je obavezan.";
        return;
      }

      this.isSaving = true;
      const payload = {
        naziv: this.genreForm.naziv,
      };

      try {
        if (this.isEditing) {
          await this.$http.put(`/zanrovi/${this.editingGenreId}`, payload);
          this.successMessage = "Žanr je uspješno izmijenjen.";
        } else {
          await this.$http.post("/zanrovi", payload);
          this.successMessage = "Žanr je uspješno dodan.";
        }

        this.resetForm();
        await this.fetchGenres();
      } catch {
        this.errorMessage = this.isEditing
          ? "Nije moguće izmijeniti žanr."
          : "Nije moguće dodati žanr.";
      } finally {
        this.isSaving = false;
      }
    },
    editGenre(genre) {
      this.errorMessage = "";
      this.successMessage = "";
      this.editingGenreId = genre.id;
      this.genreForm = {
        naziv: genre.naziv,
      };
    },
    cancelEdit() {
      this.resetForm();
    },
    async deleteGenre(genreId) {
      this.errorMessage = "";
      this.successMessage = "";

      if (!window.confirm("Želite li obrisati ovaj žanr?")) {
        return;
      }

      try {
        await this.$http.delete(`/zanrovi/${genreId}`);
        this.successMessage = "Žanr je uspješno obrisan.";
        if (this.editingGenreId === genreId) {
          this.resetForm();
        }
        await this.fetchGenres();
      } catch {
        this.errorMessage =
          "Nije moguće obrisati žanr. Provjerite je li povezan s knjigama.";
      }
    },
    resetForm() {
      this.editingGenreId = null;
      this.genreForm = {
        naziv: "",
      };
    },
  },
  created() {
    this.fetchGenres();
  },
};
</script>
