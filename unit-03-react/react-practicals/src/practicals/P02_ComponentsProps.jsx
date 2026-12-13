/**
 * P02 - Functional components and props: an e-commerce product listing.
 * Concepts: splitting UI into components, passing props (strings, numbers, booleans, arrays, functions),
 * destructuring with default values, props.children, composition, props are read-only.
 * Author: sandeeprsuthar
 */
import { useState } from "react";

function Price({ amount, discount = 0 }) {                     // default value for an optional prop
  const final = amount - (amount * discount) / 100;
  return (
    <p>
      <strong>Rs. {final.toFixed(0)}</strong>{" "}
      {discount > 0 && <s className="muted">Rs. {amount}</s>} {discount > 0 && <span className="badge">{discount}% off</span>}
    </p>
  );
}

function Rating({ stars }) {
  return <span title={stars + " stars"}>{"★".repeat(Math.round(stars))}{"☆".repeat(5 - Math.round(stars))} {stars}</span>;
}

function ProductCard({ name, price, discount, rating, tags = [], inStock = true, onAdd }) {
  return (
    <div className="card">
      <h3 style={{ margin: "0 0 4px" }}>{name}</h3>
      <Rating stars={rating} />
      <Price amount={price} discount={discount} />
      <div className="muted">{tags.map(t => "#" + t).join(" ")}</div>
      <button className="primary" disabled={!inStock} onClick={() => onAdd(name)}>{inStock ? "Add to cart" : "Out of stock"}</button>
    </div>
  );
}

function Section({ title, children }) {                         // children = whatever is written between the tags
  return (
    <section>
      <h2>{title}</h2>
      {children}
    </section>
  );
}

export default function P02_ComponentsProps() {
  const [cart, setCart] = useState([]);
  const add = name => {
    setCart(c => [...c, name]);
    console.log("P02 onAdd prop called by child with:", name);
  };
  return (
    <>
      <h1>P02 - Components and props</h1>
      <Section title={`Deals of the day (cart: ${cart.length})`}>
        <div className="grid">
          <ProductCard name="Wireless Mouse" price={899} discount={20} rating={4.3} tags={["electronics", "office"]} onAdd={add} />
          <ProductCard name="Java Book" price={650} rating={4.7} tags={["books"]} onAdd={add} />
          <ProductCard name="Mechanical Keyboard" price={3499} discount={10} rating={4.5} tags={["electronics"]} inStock={false} onAdd={add} />
        </div>
      </Section>
      <Section title="Cart">
        <p id="cart">{cart.length ? cart.join(", ") : "Cart is empty"}</p>
      </Section>
    </>
  );
}

/* =================================== OUTPUT ===================================
Run: npm run dev  ->  open http://localhost:5173/p02
Screenshot(s): screenshots/P02_ComponentsProps.png
User actions performed: clicked text=Add to cart >> nth=0; clicked text=Add to cart >> nth=1; clicked text=Add to cart >> nth=0
--------------------------------------------------------------------------------
Screen text after the actions:
  P02 - Components and props
  Deals of the day (cart: 3)
  Wireless Mouse
  ★★★★☆ 4.3
  Rs. 719 Rs. 899 20% off
  #electronics #office
  Add to cart
  Java Book
  ★★★★★ 4.7
  Rs. 650
  #books
  Add to cart
  Mechanical Keyboard
  ★★★★★ 4.5
  Rs. 3149 Rs. 3499 10% off
  #electronics
  Out of stock
  Cart
  Wireless Mouse, Java Book, Wireless Mouse

Browser console:
  P02 onAdd prop called by child with: Wireless Mouse
  P02 onAdd prop called by child with: Java Book
  P02 onAdd prop called by child with: Wireless Mouse
*/
