{
  system ? builtins.currentSystem,
  nixpkgs ? fetchTarball "https://github.com/NixOS/nixpkgs/tarball/nixos-25.05";
}:
let
  pkgs = import nixpkgs {
    config      = {};
    overlays    = [];
    inherit system;
  };
in

pkgs.callPackage ./build.nix {}
