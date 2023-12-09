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
          <td>{{ book.title }}</td>
          <td>{{ book.author }}</td>
          <td>{{ book.year }}</td>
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
      <input v-model="newBook.title" placeholder="Naslov" />
      <input v-model="newBook.author" placeholder="Autor" />
      <input v-model="newBook.year" placeholder="Godina izdanja" />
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
        title: '',
        author: '',
        year: null,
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
        .post('/api/books', this.newBook)
        .then(() => {
          this.fetchBooks();
          this.newBook = { title: '', author: '', year: null };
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
