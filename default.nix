{
  system ? builtins.currentSystem,
  nixpkgs ? fetchTarball "https://github.com/NixOS/nixpkgs/tarball/nixos-25.05",
}:
let
  pkgs = import nixpkgs {
    config      = {};
    overlays    = [];
    inherit system;
  };
  voteflix = pkgs.callPackage ./voteflix.nix { };
in
{
  inherit voteflix;
  shell = pkgs.mkShellNoCC {
    inputsFrom = [ voteflix ];
    LOCALE_ARCHIVE = "${pkgs.glibcLocales}/lib/locale/locale-archive";
  };
}
