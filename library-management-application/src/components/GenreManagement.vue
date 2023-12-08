<template>
  <div>
    <h2>Upravljanje žanrovima</h2>

    <!-- Prikaz popisa žanrova -->
    <ul>
      <li v-for="genre in genres" :key="genre.id">
        {{ genre.name }}
        <button type="button" @click="editGenre(genre)">Uredi</button>
        <button type="button" @click="deleteGenre(genre.id)">Obriši</button>
      </li>
    </ul>

    <!-- Obrazac za dodavanje žanra -->
    <h3>Dodaj žanr</h3>
    <form @submit.prevent="addGenre">
      <input v-model="newGenre.name" placeholder="Naziv žanra" />
      <button type="submit">Dodaj</button>
    </form>
  </div>
</template>

<script>
export default {
  data() {
    return {
      genres: [],
      newGenre: {
        name: '',
      },
    };
  },
  methods: {
    fetchGenres() {
      this.$http
        .get('/api/genres')
        .then(({ data }) => {
          this.genres = data;
        })
        .catch((error) => {
          console.error('Greška prilikom dohvaćanja žanrova:', error);
        });
    },
    addGenre() {
      this.$http
        .post('/api/genres', this.newGenre)
        .then(() => {
          this.fetchGenres();
          this.newGenre = { name: '' };
        })
        .catch((error) => {
          console.error('Greška prilikom dodavanja žanra:', error);
        });
    },
    editGenre(genre) {
      console.log(genre);
      // Implementirajte funkcionalnost za uređivanje žanra
    },
    deleteGenre(genreId) {
      this.$http
        .delete(`/api/genres/${genreId}`)
        .then(() => {
          this.fetchGenres();
        })
        .catch((error) => {
          console.error('Greška prilikom brisanja žanra:', error);
        });
    },
  },
  created() {
    this.fetchGenres();
  },
};
</script>
