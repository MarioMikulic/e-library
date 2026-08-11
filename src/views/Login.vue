<template>
  <div class="login-page">
    <section class="login-hero" aria-label="E-Knjižnica">
      <div class="login-brand">
        <svg class="login-brand-icon" viewBox="0 0 24 24" aria-hidden="true">
          <path
            d="M5 4.8C5 3.8 5.8 3 6.8 3H19v15.2c0 1-.8 1.8-1.8 1.8H6.8A1.8 1.8 0 0 1 5 18.2V4.8Zm2 0v11.4c.5-.2 1-.2 1.6-.2H17V5H7Zm1.6 13.2c-.9 0-1.6.4-1.6.9s.7.9 1.6.9H17V18H8.6Z"
            fill="currentColor"
          />
        </svg>
        E-Knjižnica
      </div>
      <h1>
        Sve knjige.<br />
        Jedno mjesto.
      </h1>
      <p>
        Profesionalni sustav za pregled fonda, rezervacije, posudbe i
        administraciju knjižnice.
      </p>
      <p class="login-support">
        Pristup za administratore, knjižničare i studente.
      </p>

      <div class="library-visual" aria-hidden="true">
        <div class="shelf shelf-top">
          <span class="book book-navy"></span>
          <span class="book book-blue"></span>
          <span class="book book-slate"></span>
          <span class="book book-thin"></span>
        </div>
        <div class="shelf shelf-bottom">
          <span class="book book-blue book-tall"></span>
          <span class="book book-slate"></span>
          <span class="book book-navy"></span>
          <span class="book book-lean"></span>
          <span class="book book-thin"></span>
        </div>
      </div>
    </section>

    <section class="login-card">
      <h2>Prijava</h2>
      <p>Unesite korisničko ime i lozinku za pristup sustavu.</p>

      <form @submit.prevent="login">
        <label class="form-field">
          <span>Korisničko ime</span>
          <input
            type="text"
            v-model="username"
            autocomplete="username"
            placeholder="npr. student"
          />
        </label>

        <label class="form-field">
          <span>Lozinka</span>
          <input
            type="password"
            v-model="password"
            autocomplete="current-password"
            placeholder="Unesite lozinku"
          />
        </label>

        <button type="submit" :disabled="isSubmitting">
          {{ isSubmitting ? "Prijava u tijeku..." : "Prijavi se" }}
        </button>
      </form>

      <p v-if="errorMessage" class="message message-error">
        {{ errorMessage }}
      </p>
    </section>
  </div>
</template>

<script>
export default {
  name: "LoginComponent",
  data() {
    return {
      username: "",
      password: "",
      errorMessage: "",
      isSubmitting: false,
    };
  },
  methods: {
    async login() {
      this.errorMessage = "";
      this.isSubmitting = true;

      try {
        const user = await this.$store.dispatch("login", {
          username: this.username,
          password: this.password,
        });
        this.$router.push(this.getRedirectPath(user.role));
      } catch {
        this.errorMessage = "Pogrešno korisničko ime ili lozinka.";
      } finally {
        this.isSubmitting = false;
      }
    },
    getRedirectPath(role) {
      if (role === "ADMIN") {
        return "/admin";
      }
      if (role === "KNJIZNICAR") {
        return "/knjiznicar";
      }
      if (role === "STUDENT") {
        return "/student";
      }
      return "/login";
    },
  },
};
</script>

<style scoped>
.login-page {
  align-items: center;
  gap: clamp(40px, 7vw, 96px);
}

.login-hero {
  align-self: center;
  display: grid;
  gap: 22px;
  padding-right: 0;
}

.login-brand {
  align-items: center;
  display: inline-flex;
  gap: 10px;
  margin-bottom: 38px;
}

.login-brand-icon {
  background: #eff6ff;
  border-radius: 10px;
  color: var(--color-primary);
  height: 38px;
  padding: 8px;
  width: 38px;
}

.login-hero h1 {
  letter-spacing: 0;
  max-width: 620px;
}

.login-hero p {
  margin: 0;
}

.login-support {
  color: #475569;
  font-size: 0.95rem;
  font-weight: 700;
}

.library-visual {
  background: rgba(255, 255, 255, 0.55);
  border: 1px solid rgba(148, 163, 184, 0.22);
  border-radius: 18px;
  box-shadow: 0 16px 42px rgba(15, 23, 42, 0.06);
  display: grid;
  gap: 18px;
  margin-top: 16px;
  max-width: 380px;
  padding: 24px 26px 22px;
}

.shelf {
  align-items: flex-end;
  border-bottom: 3px solid rgba(15, 23, 42, 0.16);
  display: flex;
  gap: 8px;
  height: 72px;
  padding: 0 8px 8px;
}

.shelf-bottom {
  height: 86px;
}

.book {
  background: #1e40af;
  border-radius: 4px 4px 2px 2px;
  box-shadow: inset 4px 0 0 rgba(255, 255, 255, 0.22);
  display: block;
  height: 54px;
  width: 28px;
}

.book::after {
  background: rgba(255, 255, 255, 0.38);
  border-radius: 999px;
  content: "";
  display: block;
  height: 3px;
  margin: 12px 7px 0;
}

.book-navy {
  background: #0f172a;
}

.book-blue {
  background: #2563eb;
}

.book-slate {
  background: #64748b;
  height: 46px;
}

.book-thin {
  background: #1d4ed8;
  height: 60px;
  width: 16px;
}

.book-tall {
  height: 70px;
}

.book-lean {
  background: #334155;
  height: 58px;
  transform: rotate(-7deg);
  transform-origin: bottom center;
}

.login-card {
  align-self: center;
  border-radius: 22px;
  box-shadow: 0 18px 54px rgba(15, 23, 42, 0.11);
  padding: 40px;
}

.login-card h2 {
  font-size: 2.15rem;
  letter-spacing: 0;
}

.login-card > p {
  line-height: 1.6;
  margin: 0;
}

.login-card form {
  gap: 18px;
  margin-top: 26px;
}

.login-card button[type="submit"] {
  margin-top: 4px;
  width: 100%;
}

.login-card .message {
  margin-top: 18px;
}

@media (max-width: 900px) {
  .login-page {
    align-content: center;
  }

  .login-hero {
    display: grid;
    gap: 10px;
    margin: 0 auto 18px;
    max-width: 460px;
    text-align: center;
  }

  .login-brand {
    justify-content: center;
    margin-bottom: 10px;
  }

  .login-hero h1,
  .login-hero > p,
  .login-support {
    display: none;
  }

  .library-visual {
    display: none;
  }

  .login-card {
    margin: 0 auto;
    max-width: 460px;
    padding: 32px;
    width: 100%;
  }
}
</style>
