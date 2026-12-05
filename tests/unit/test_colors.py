import pytest

from noxora_builder.utils.colors import composite, contrast_ratio, is_hex_color, to_light, with_alpha


@pytest.mark.parametrize("value", ["#121212", "#9ad5f5", "#00000000"])
def test_valid_hex(value: str) -> None:
    assert is_hex_color(value)


@pytest.mark.parametrize("value", ["121212", "#12121", "#GGGGGG", "#1212121", "red"])
def test_invalid_hex(value: str) -> None:
    assert not is_hex_color(value)


def test_with_alpha() -> None:
    assert with_alpha("#9AD5F5", 0.5) == "#9AD5F580"
    with pytest.raises(ValueError):
        with_alpha("#9AD5F5", 1.5)


def test_contrast_extremes() -> None:
    assert contrast_ratio("#FFFFFF", "#000000") == pytest.approx(21.0)
    assert contrast_ratio("#777777", "#777777") == pytest.approx(1.0)


def test_contrast_known_value() -> None:
    # WebAIM reference: #767676 on white is 4.54:1
    assert contrast_ratio("#767676", "#FFFFFF") == pytest.approx(4.54, abs=0.01)


def test_composite_flattens_alpha() -> None:
    assert composite("#FFFFFF80", "#000000") == "#808080"
    assert composite("#123456", "#000000") == "#123456"


def test_light_variant_inverts_surfaces() -> None:
    assert contrast_ratio(to_light("#121212"), "#000000") > 15
    assert to_light("#9AD5F580").endswith("80")
