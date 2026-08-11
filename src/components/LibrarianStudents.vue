<template>
  <div class="content-stack">
    <header class="page-header">
      <h3>Studenti</h3>
      <p>Pretražite studente i otvorite njihovu karticu posudbi.</p>
    </header>

    <p v-if="errorMessage" class="message message-error">{{ errorMessage }}</p>

    <section class="data-panel">
      <div class="panel-header">
        <div>
          <h3>Popis studenata</h3>
          <p>Pretraga radi po korisničkom imenu.</p>
        </div>
      </div>

      <form class="toolbar" @submit.prevent="fetchStudents">
        <input
          v-model.trim="searchTerm"
          placeholder="Pretraži studente"
          aria-label="Pretraži studente"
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

      <p v-if="isLoading" class="message-loading">Učitavanje studenata...</p>

      <div v-else-if="students.length" class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Korisničko ime</th>
              <th>Akcije</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="student in students" :key="student.id">
              <td>
                <strong>{{ student.korisnickoIme }}</strong>
              </td>
              <td>
                <router-link
                  class="action-link"
                  :to="`/knjiznicar/students/${student.id}`"
                >
                  Pregled
                </router-link>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <p v-else class="message-empty">Trenutno nema studenata.</p>
    </section>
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
        this.errorMessage = "Nije moguće dohvatiti studente.";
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
