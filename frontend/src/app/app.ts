import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { CartDrawer } from './components/cart-drawer/cart-drawer';
import { Navbar } from './components/navbar/navbar';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, Navbar, CartDrawer],
  template: `
    <app-navbar />
    <main>
      <router-outlet />
    </main>
    <app-cart-drawer />
    <footer class="pie">PixelVault · Desarrollo Web Integrado · Spring Boot + Angular</footer>
  `,
})
export class App {}
