{
  system ? builtins.currentSystem,
  nixpkgs ? fetchTarball "https://github.com/NixOS/nixpkgs/tarball/nixos-25.05",
}:
(import ./. { system = system; nixpkgs = nixpkgs; }).shell
