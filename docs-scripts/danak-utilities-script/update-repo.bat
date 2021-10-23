git config --global credential.helper store
git fetch --depth 1
git reset --hard origin/develop
git clean -dfx