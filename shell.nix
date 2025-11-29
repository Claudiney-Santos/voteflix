{
  system ? builtins.currentSystem,
  nixpkgs ? fetchTarball "https://github.com/NixOS/nixpkgs/tarball/nixos-25.05",
} @ inputs:
(import ./. inputs).shell
