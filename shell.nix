{
  system ? builtins.currentSystem,
  nixpkgs ? fetchTarball "https://github.com/NixOS/nixpkgs/tarball/nixos-25.05",
}:
(import ./. { inherit system nixpkgs; }).shell
