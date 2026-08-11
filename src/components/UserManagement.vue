<template>
  <div class="content-stack">
    <header class="page-header">
      <h2>Upravljanje korisnicima</h2>
      <p>Dodajte i održavajte korisničke račune studenata i knjižničara.</p>
    </header>

    <p v-if="errorMessage" class="message message-error">{{ errorMessage }}</p>
    <p v-if="successMessage" class="message message-success">
      {{ successMessage }}
    </p>

    <section class="data-panel">
      <div class="panel-header">
        <div>
          <h3>Popis korisnika</h3>
          <p>Lozinke se ne prikazuju u tablici.</p>
        </div>
      </div>

      <p v-if="isLoading" class="message-loading">Učitavanje korisnika...</p>

      <div v-else-if="users.length" class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Korisničko ime</th>
              <th>Razina ovlasti</th>
              <th>Akcije</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="user in users" :key="user.id">
              <td>
                <strong>{{ user.korisnickoIme }}</strong>
              </td>
              <td>
                <span class="badge">{{ displayRole(user.razinaOvlasti) }}</span>
              </td>
              <td>
                <div class="row-actions">
                  <button
                    type="button"
                    class="btn-secondary"
                    @click="editUser(user)"
                  >
                    Uredi
                  </button>
                  <button
                    type="button"
                    class="btn-danger"
                    @click="deleteUser(user)"
                  >
                    Obriši
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <p v-else class="message-empty">Trenutno nema korisnika.</p>
    </section>

    <section class="form-panel">
      <div class="panel-header">
        <div>
          <h3>{{ isEditing ? "Uredi korisnika" : "Dodaj korisnika" }}</h3>
          <p>Administracija je namijenjena studentima i knjižničarima.</p>
        </div>
      </div>

      <form @submit.prevent="saveUser">
        <div class="form-grid">
          <label class="form-field">
            <span>Korisničko ime</span>
            <input v-model.trim="userForm.korisnickoIme" />
          </label>

          <label class="form-field">
            <span>{{ isEditing ? "Nova lozinka" : "Lozinka" }}</span>
            <input
              v-model="userForm.lozinka"
              type="password"
              :placeholder="
                isEditing ? 'Ostavi prazno za postojeću lozinku' : ''
              "
            />
          </label>

          <label class="form-field">
            <span>Razina ovlasti</span>
            <select v-model="userForm.razinaOvlasti">
              <option disabled value="">Odaberi razinu ovlasti</option>
              <option value="Student">Student</option>
              <option value="Knjiznicar">Knjižničar</option>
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
const emptyUserForm = () => ({
  korisnickoIme: "",
  lozinka: "",
  razinaOvlasti: "",
});

export default {
  data() {
    return {
      users: [],
      userForm: emptyUserForm(),
      editingUserId: null,
      isLoading: false,
      isSaving: false,
      errorMessage: "",
      successMessage: "",
    };
  },
  computed: {
    isEditing() {
      return this.editingUserId !== null;
    },
    currentUserId() {
      return this.$store.state.user && this.$store.state.user.id;
    },
  },
  methods: {
    async fetchUsers() {
      this.isLoading = true;
      this.errorMessage = "";

      try {
        const { data } = await this.$http.get("/korisnici");
        this.users = data;
      } catch {
        this.errorMessage = "Nije moguće dohvatiti korisnike.";
      } finally {
        this.isLoading = false;
      }
    },
    async saveUser() {
      this.errorMessage = "";
      this.successMessage = "";

      if (!this.userForm.korisnickoIme) {
        this.errorMessage = "Korisničko ime je obavezno.";
        return;
      }

      if (!this.isEditing && !this.userForm.lozinka) {
        this.errorMessage = "Lozinka je obavezna kod dodavanja korisnika.";
        return;
      }

      if (!this.userForm.razinaOvlasti) {
        this.errorMessage = "Razina ovlasti je obavezna.";
        return;
      }

      const payload = {
        korisnickoIme: this.userForm.korisnickoIme,
        razinaOvlasti: this.userForm.razinaOvlasti,
      };

      if (this.userForm.lozinka) {
        payload.lozinka = this.userForm.lozinka;
      }

      this.isSaving = true;

      try {
        if (this.isEditing) {
          await this.$http.put(`/korisnici/${this.editingUserId}`, payload);
          this.successMessage = "Korisnik je uspješno izmijenjen.";
        } else {
          await this.$http.post("/korisnici", payload);
          this.successMessage = "Korisnik je uspješno dodan.";
        }

        this.resetForm();
        await this.fetchUsers();
      } catch {
        this.errorMessage = this.isEditing
          ? "Nije moguće izmijeniti korisnika. Provjerite korisničko ime."
          : "Nije moguće dodati korisnika. Provjerite korisničko ime.";
      } finally {
        this.isSaving = false;
      }
    },
    editUser(user) {
      this.errorMessage = "";
      this.successMessage = "";
      this.editingUserId = user.id;
      this.userForm = {
        korisnickoIme: user.korisnickoIme,
        lozinka: "",
        razinaOvlasti: user.razinaOvlasti,
      };
    },
    cancelEdit() {
      this.resetForm();
    },
    async deleteUser(user) {
      this.errorMessage = "";
      this.successMessage = "";

      if (user.id === this.currentUserId) {
        this.errorMessage =
          "Ne možete obrisati trenutno prijavljenog administratora.";
        return;
      }

      if (
        !window.confirm(`Želite li obrisati korisnika "${user.korisnickoIme}"?`)
      ) {
        return;
      }

      try {
        await this.$http.delete(`/korisnici/${user.id}`);
        this.successMessage = "Korisnik je uspješno obrisan.";
        if (this.editingUserId === user.id) {
          this.resetForm();
        }
        await this.fetchUsers();
      } catch {
        this.errorMessage =
          "Nije moguće obrisati korisnika. Provjerite je li povezan s drugim podacima.";
      }
    },
    resetForm() {
      this.editingUserId = null;
      this.userForm = emptyUserForm();
    },
    displayRole(role) {
      if (role === "Knjiznicar") {
        return "Knjižničar";
      }

      return role;
    },
  },
  created() {
    this.fetchUsers();
  },
};
</script>
