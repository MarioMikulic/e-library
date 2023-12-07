<template>
  <div>
    <h2>Administratorsko sučelje</h2>
    <router-link to="/admin/users">Upravljanje korisnicima</router-link>
    <router-link to="/admin/books">Upravljanje knjigama</router-link>
    <router-link to="/admin/genres">Upravljanje žanrovima</router-link>
    <router-view></router-view>
  </div>
</template>
