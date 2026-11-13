import os
import urllib.request

assets = r'C:\Users\dogst\AppData\Local\Temp\opencode\grim_clean\build\source\assets'
os.makedirs(assets, exist_ok=True)
items = {
    'bird-source.jpg': 'https://upload.wikimedia.org/wikipedia/commons/7/75/Crested_Myna001.jpg',
    'woman-source.jpg': 'https://thumb.wikimedia.org/wikipedia/commons/thumb/b/b6/Willem_Drost_-_Young_Woman_in_a_Pearl_Necklace_-_MET.jpg/1280px-Willem_Drost_-_Young_Woman_in_a_Pearl_Necklace_-_MET.jpg',
}
for name, url in items.items():
    path = os.path.join(assets, name)
    request = urllib.request.Request(url, headers={'User-Agent': 'GrimReadme/1.0'})
    with urllib.request.urlopen(request, timeout=60) as response:
        data = response.read()
    open(path, 'wb').write(data)
    print(name, len(data))
