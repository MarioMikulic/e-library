<template>
  <div>
    <h3>Studenti</h3>

    <p v-if="errorMessage">{{ errorMessage }}</p>

    <form @submit.prevent="fetchStudents">
      <input v-model.trim="searchTerm" placeholder="Pretrazi studente" />
      <button type="submit">Pretrazi</button>
      <button v-if="searchTerm" type="button" @click="clearSearch">
        Ocisti
      </button>
    </form>

    <p v-if="isLoading">Ucitavanje studenata...</p>

    <table v-else-if="students.length">
      <thead>
        <tr>
          <th>Korisnicko ime</th>
          <th>Akcije</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="student in students" :key="student.id">
          <td>{{ student.korisnickoIme }}</td>
          <td>
            <router-link :to="`/knjiznicar/students/${student.id}`">
              Pregled
            </router-link>
          </td>
        </tr>
      </tbody>
    </table>

    <p v-else>Trenutno nema studenata.</p>
  </div>
</template>

<script>
export default {
  name: "LibrarianStudents",
  data() {
    return {
      students: [],
      searchTerm: "",
      isLoading: false,
      errorMessage: "",
    };
  },
  methods: {
    async fetchStudents() {
      this.isLoading = true;
      this.errorMessage = "";

      try {
        const { data } = await this.$http.get("/korisnici/studenti", {
          params: this.searchTerm
            ? {
                search: this.searchTerm,
              }
            : {},
        });
        this.students = data;
      } catch {
        this.errorMessage = "Nije moguce dohvatiti studente.";
      } finally {
        this.isLoading = false;
      }
    },
    async clearSearch() {
      this.searchTerm = "";
      await this.fetchStudents();
    },
  },
  created() {
    this.fetchStudents();
  },
};
</script>
