module.exports = {
  root: true,
  env: {
    node: true,
    jest: true,
  },
  extends: [
    'plugin:vue/vue3-essential',
    '@vue/airbnb',
  ],
  parserOptions: {
    parser: '@babel/eslint-parser',
    requireConfigFile: false,
  },
  rules: {
    'import/no-unresolved': 'off',
    'import/extensions': ['error', {
      js: 'never',
      vue: 'never',
    }],
    'linebreak-style': 'off',
    'vue/max-len': 'off',
  },
};
