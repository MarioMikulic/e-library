<!-- UserManagement.vue -->
<template>
  <div>
    <h2>Upravljanje korisnicima</h2>

    <!-- Prikaz popisa korisnika -->
    <table>
      <thead>
        <tr>
          <th>ID</th>
          <th>Ime</th>
          <th>Prezime</th>
          <th>Email</th>
          <th>Akcije</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="user in users" :key="user.id">
          <td>{{ user.id }}</td>
          <td>{{ user.firstName }}</td>
          <td>{{ user.lastName }}</td>
          <td>{{ user.email }}</td>
          <td>
            <button type="button" @click="editUser(user)">Uredi</button>
            <button type="button" @click="deleteUser(user.id)">Obriši</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- Obrazac za unos novog korisnika -->
    <h3>Dodaj novog korisnika</h3>
    <form @submit.prevent="addUser">
      <input v-model="newUser.firstName" placeholder="Ime" />
      <input v-model="newUser.lastName" placeholder="Prezime" />
      <input v-model="newUser.email" placeholder="Email" />
      <button type="submit">Spremi</button>
    </form>
  </div>
</template>

<script>
export default {
  data() {
    return {
      users: [], // Popis korisnika
      newUser: {
        firstName: '',
        lastName: '',
        email: '',
      },
    };
  },
  methods: {
    // Dohvati popis korisnika
    fetchUsers() {
      this.$http
        .get('/api/users')
        .then(({ data }) => {
          this.users = data;
        })
        .catch((error) => {
          console.error('Greška prilikom dohvaćanja korisnika:', error);
        });
    },
    addUser() {
      this.$http
        .post('/api/users', this.newUser)
        .then(() => {
          // Nakon uspješnog dodavanja, ažurirajte popis korisnika i resetirajte obrazac
          this.fetchUsers(); // Ažuriranje popisa korisnika
          this.newUser = { firstName: '', lastName: '', email: '' }; // Resetiranje obrasca
        })
        .catch((error) => {
          console.error('Greška prilikom dodavanja korisnika:', error);
        });
    },

    // Uredi postojećeg korisnika (trebate implementirati Axios poziv)
    editUser(user) {
      this.$http
        .put(`/api/users/${user.id}`, user)
        .then(() => {
          // Nakon uspješnog uređivanja, ažurirajte popis korisnika
          this.fetchUsers(); // Ažuriranje popisa korisnika
        })
        .catch((error) => {
          console.error('Greška prilikom uređivanja korisnika:', error);
        });
    },

    // Obriši korisnika (trebate implementirati Axios poziv)
    deleteUser(userId) {
      this.$http
        .delete(`/api/users/${userId}`)
        .then(() => {
          // Nakon uspješnog brisanja, ažurirajte popis korisnika
          this.fetchUsers(); // Ažuriranje popisa korisnika
        })
        .catch((error) => {
          console.error('Greška prilikom brisanja korisnika:', error);
        });
    },
  },
  created() {
    this.fetchUsers(); // Dohvati popis korisnika pri učitavanju komponente
  },
};
</script>
