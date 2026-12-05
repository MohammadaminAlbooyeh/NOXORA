use std::collections::HashMap;

#[derive(Debug, Clone)]
struct Config<'a> {
    name: &'a str,
    retries: u32,
}

fn main() -> Result<(), Box<dyn std::error::Error>> {
    let mut scores: HashMap<&str, f64> = HashMap::new();
    let cfg = Config { name: "noxora", retries: 3 };
    scores.insert(cfg.name, 0.75);
    match scores.get("noxora") {
        Some(score) if *score > 0.5 => println!("{} passed: {score:.2}", cfg.name),
        _ => println!("no score"),
    }
    Ok(())
}
