<!-- korisnikManagement.vue -->
<template>
  <div>
    <h2>Upravljanje korisnicima</h2>

    <!-- Prikaz popisa korisnika -->
    <table>
      <thead>
        <tr>
          <th>ID</th>
          <th>Korisnicko ime</th>
          <th>Razina ovlasti</th>
          <th>Akcije</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="korisnik in korisnici" :key="korisnik.id">
          <td>{{ korisnik.id }}</td>
          <td>{{ korisnik.korisnickoIme }}</td>
          <td>{{ korisnik.razinaOvlasti }}</td>
          <td>
            <button type="button" @click="izmjeniKorisnika(korisnik)">Uredi</button>
            <button type="button" @click="izbrisiKorisnika(korisnik.id)">Obriši</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- Obrazac za unos novog korisnika -->
    <h3>Dodaj novog korisnika</h3>
    <form @submit.prevent="dodajKorisnika">
      <input v-model="noviKorisnik.korisnickoIme" placeholder="Korisnicko ime" />
      <input v-model="noviKorisnik.lozinka" placeholder="Lozinka" />
      <select aria-label="Razina ovlasti" v-model="noviKorisnik.razinaOvlasti">
        <option>Administrator</option>
        <option>Knjiznicar</option>
        <option>Student</option>
      </select>
      <button type="submit">Spremi</button>
    </form>
  </div>
</template>

<script>
export default {
  data() {
    return {
      korisnici: [], // Popis korisnika
      noviKorisnik: {
        korisnickoIme: '',
        lozinka: '',
        razinaOvlasti: 'Student',
      },
    };
  },
  methods: {
    // Dohvati popis korisnika
    dohvatiKorisnike() {
      this.$http
        .get('/korisnici')
        .then(({ data }) => {
          this.korisnici = data;
        })
        .catch((error) => {
          console.error('Greška prilikom dohvaćanja korisnika:', error);
        });
    },
    dodajKorisnika() {
      this.$http
        .post('/korisnici', this.noviKorisnik)
        .then(() => {
          // Nakon uspješnog dodavanja, ažurirajte popis korisnika i resetirajte obrazac
          this.dohvatiKorisnike(); // Ažuriranje popisa korisnika
          this.noviKorisnik = {
            korisnickoIme: '',
            lozinka: '',
            razinaOvlasti: 'Student',
          }; // Resetiranje obrasca
        })
        .catch((error) => {
          console.error('Greška prilikom dodavanja korisnika:', error);
        });
    },

    // Uredi postojećeg korisnika (trebate implementirati Axios poziv)
    izmjeniKorisnika(korisnik) {
      this.$http
        .put(`/api/korisniks/${korisnik.id}`, korisnik)
        .then(() => {
          // Nakon uspješnog uređivanja, ažurirajte popis korisnika
          this.dohvatiKorisnike(); // Ažuriranje popisa korisnika
        })
        .catch((error) => {
          console.error('Greška prilikom uređivanja korisnika:', error);
        });
    },

    // Obriši korisnika (trebate implementirati Axios poziv)
    izbrisiKorisnika(korisnikId) {
      this.$http
        .delete(`/korisnici/${korisnikId}`)
        .then(() => {
          // Nakon uspješnog brisanja, ažurirajte popis korisnika
          this.dohvatiKorisnike(); // Ažuriranje popisa korisnika
        })
        .catch((error) => {
          console.error('Greška prilikom brisanja korisnika:', error);
        });
    },
  },
  created() {
    this.dohvatiKorisnike(); // Dohvati popis korisnika pri učitavanju komponente
  },
};
</script>
