<!-- BookManagement.vue -->
<template>
  <div>
    <h2>Upravljanje knjigama</h2>

    <!-- Prikaz popisa knjiga -->
    <table>
      <thead>
        <tr>
          <th>Naslov</th>
          <th>Autor</th>
          <th>Godina izdanja</th>
          <th>Opcije</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="book in books" :key="book.id">
          <td>{{ book.naslov }}</td>
          <td>{{ book.autor }}</td>
          <td>{{ book.godinaIzdanja }}</td>
          <td>
            <button type="button" @click="editBook(book)">Uredi</button>
            <button type="button" @click="deleteBook(book.id)">Obriši</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- Obrazac za dodavanje knjige -->
    <h3>Dodaj knjigu</h3>
    <form @submit.prevent="addBook">
      <input v-model="newBook.naslov" placeholder="Naslov" />
      <input v-model="newBook.autor" placeholder="Autor" />
      <input v-model="newBook.godinaIzdanja" placeholder="Godina izdanja" />
      <input v-model="newBook.dostupnoKopija" placeholder="Dostupno kopija" />
      <button type="submit">Dodaj</button>
    </form>
  </div>
</template>

<script>
export default {
  data() {
    return {
      books: [],
      newBook: {
        naslov: '',
        autor: '',
        godinaIzdanja: 0,
        dostupnoKopija: 0,
      },
    };
  },
  methods: {
    fetchBooks() {
      this.$http
        .get('/knjige', {
          withCredentials: true,
        })
        .then(({ data }) => {
          this.books = data;
        })
        .catch((error) => {
          console.error('Greška prilikom dohvaćanja knjiga:', error);
        });
    },
    addBook() {
      this.$http
        .post('/knjige', this.newBook)
        .then(() => {
          this.fetchBooks();
          this.newBook = {
            naslov: '', autor: '', godinaIzdanja: 0, dostupnoKopija: 0,
          };
        })
        .catch((error) => {
          console.error('Greška prilikom dodavanja knjige:', error);
        });
    },
    editBook(book) {
      console.log(book);
      // Implementirajte funkcionalnost za uređivanje knjige
    },
    deleteBook(bookId) {
      this.$http
        .delete(`/api/books/${bookId}`)
        .then(() => {
          this.fetchBooks();
        })
        .catch((error) => {
          console.error('Greška prilikom brisanja knjige:', error);
        });
    },
  },
  created() {
    this.fetchBooks();
  },
};
</script>
