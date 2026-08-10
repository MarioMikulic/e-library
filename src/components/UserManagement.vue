<template>
  <div>
    <h2>Upravljanje korisnicima</h2>

    <p v-if="errorMessage">{{ errorMessage }}</p>
    <p v-if="successMessage">{{ successMessage }}</p>

    <p v-if="isLoading">Ucitavanje korisnika...</p>

    <table v-else-if="users.length">
      <thead>
        <tr>
          <th>Korisnicko ime</th>
          <th>Razina ovlasti</th>
          <th>Akcije</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="user in users" :key="user.id">
          <td>{{ user.korisnickoIme }}</td>
          <td>{{ user.razinaOvlasti }}</td>
          <td>
            <button type="button" @click="editUser(user)">Uredi</button>
            <button type="button" @click="deleteUser(user)">Obrisi</button>
          </td>
        </tr>
      </tbody>
    </table>

    <p v-else>Trenutno nema korisnika.</p>

    <h3>{{ isEditing ? "Uredi korisnika" : "Dodaj korisnika" }}</h3>
    <form @submit.prevent="saveUser">
      <label>
        Korisnicko ime
        <input v-model.trim="userForm.korisnickoIme" />
      </label>

      <label>
        {{ isEditing ? "Nova lozinka" : "Lozinka" }}
        <input
          v-model="userForm.lozinka"
          type="password"
          :placeholder="isEditing ? 'Ostavi prazno za postojecu lozinku' : ''"
        />
      </label>

      <label>
        Razina ovlasti
        <select v-model="userForm.razinaOvlasti">
          <option disabled value="">Odaberi razinu ovlasti</option>
          <option value="Student">Student</option>
          <option value="Knjiznicar">Knjiznicar</option>
        </select>
      </label>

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
        this.errorMessage = "Nije moguce dohvatiti korisnike.";
      } finally {
        this.isLoading = false;
      }
    },
    async saveUser() {
      this.errorMessage = "";
      this.successMessage = "";

      if (!this.userForm.korisnickoIme) {
        this.errorMessage = "Korisnicko ime je obavezno.";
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
          this.successMessage = "Korisnik je uspjesno izmijenjen.";
        } else {
          await this.$http.post("/korisnici", payload);
          this.successMessage = "Korisnik je uspjesno dodan.";
        }

        this.resetForm();
        await this.fetchUsers();
      } catch {
        this.errorMessage = this.isEditing
          ? "Nije moguce izmijeniti korisnika. Provjerite korisnicko ime."
          : "Nije moguce dodati korisnika. Provjerite korisnicko ime.";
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
          "Ne mozete obrisati trenutno prijavljenog administratora.";
        return;
      }

      if (
        !window.confirm(`Zelite li obrisati korisnika "${user.korisnickoIme}"?`)
      ) {
        return;
      }

      try {
        await this.$http.delete(`/korisnici/${user.id}`);
        this.successMessage = "Korisnik je uspjesno obrisan.";
        if (this.editingUserId === user.id) {
          this.resetForm();
        }
        await this.fetchUsers();
      } catch {
        this.errorMessage =
          "Nije moguce obrisati korisnika. Provjerite je li povezan s drugim podacima.";
      }
    },
    resetForm() {
      this.editingUserId = null;
      this.userForm = emptyUserForm();
    },
  },
  created() {
    this.fetchUsers();
  },
};
</script>
