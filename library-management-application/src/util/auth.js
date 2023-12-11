import axios from 'axios';
import store from '@/store';

async function fetchUserinfo() {
  try {
    const response = await axios.get('/korisnik', { withCredentials: true });
    if (response.data) {
      const user = response.data; // Pretpostavljamo da API vraća korisničke podatke
      console.log(user);
      store.commit('setUser', user); // Pozovite mutaciju za postavljanje korisnika
    }
  } catch (error) {
    // Nastavi s normalnim radom
  }
}

export default fetchUserinfo;
