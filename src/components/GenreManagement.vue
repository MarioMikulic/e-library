<template>
  <div>
    <h2>Upravljanje zanrovima</h2>

    <p v-if="errorMessage">{{ errorMessage }}</p>
    <p v-if="successMessage">{{ successMessage }}</p>

    <p v-if="isLoading">Ucitavanje zanrova...</p>

    <ul v-else-if="genres.length">
      <li v-for="genre in genres" :key="genre.id">
        {{ genre.naziv }}
        <button type="button" @click="editGenre(genre)">Uredi</button>
        <button type="button" @click="deleteGenre(genre.id)">Obrisi</button>
      </li>
    </ul>

    <p v-else>Trenutno nema zanrova.</p>

    <h3>{{ isEditing ? "Uredi zanr" : "Dodaj zanr" }}</h3>
    <form @submit.prevent="saveGenre">
      <input v-model.trim="genreForm.naziv" placeholder="Naziv zanra" />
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
        this.errorMessage = "Nije moguce dohvatiti zanrove.";
      } finally {
        this.isLoading = false;
      }
    },
    async saveGenre() {
      this.errorMessage = "";
      this.successMessage = "";

      if (!this.genreForm.naziv) {
        this.errorMessage = "Naziv zanra je obavezan.";
        return;
      }

      this.isSaving = true;
      const payload = {
        naziv: this.genreForm.naziv,
      };

      try {
        if (this.isEditing) {
          await this.$http.put(`/zanrovi/${this.editingGenreId}`, payload);
          this.successMessage = "Zanr je uspjesno izmijenjen.";
        } else {
          await this.$http.post("/zanrovi", payload);
          this.successMessage = "Zanr je uspjesno dodan.";
        }

        this.resetForm();
        await this.fetchGenres();
      } catch {
        this.errorMessage = this.isEditing
          ? "Nije moguce izmijeniti zanr."
          : "Nije moguce dodati zanr.";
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

      if (!window.confirm("Zelite li obrisati ovaj zanr?")) {
        return;
      }

      try {
        await this.$http.delete(`/zanrovi/${genreId}`);
        this.successMessage = "Zanr je uspjesno obrisan.";
        if (this.editingGenreId === genreId) {
          this.resetForm();
        }
        await this.fetchGenres();
      } catch {
        this.errorMessage =
          "Nije moguce obrisati zanr. Provjerite je li povezan s knjigama.";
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
