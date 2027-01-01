"""Read-only checks shared by screenshot tools. Never convert a high-depth source silently."""
def check_image(image, max_pixels):
    if not 0 < image.width * image.height <= max_pixels:
        raise ValueError("unsupported pixel count")
    if image.format == "PNG":
        stream = image.fp
        pos = stream.tell()
        try:
            stream.seek(24)  # PNG IHDR bit depth, before Pillow reduces samples to 8 bits
            if stream.read(1) != b"\x08":
                raise ValueError("Normalize the PNG to 8 bits per channel first")
        finally:
            stream.seek(pos)
    if image.mode not in ("RGB", "RGBA") or image.info.get("icc_profile") or image.info.get("transparency") is not None:
        raise ValueError("Normalize to opaque sRGB RGB/RGBA without embedded profile")
    if getattr(image, "n_frames", 1) != 1 or image.getexif().get(274, 1) != 1:
        raise ValueError("Use a single frame with normal orientation")
    if image.mode == "RGBA" and image.getchannel("A").getextrema() != (255, 255):
        raise ValueError("Composite transparent pixels explicitly first")
