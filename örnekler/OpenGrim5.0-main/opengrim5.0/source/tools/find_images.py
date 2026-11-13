import json
import urllib.parse
import urllib.request


def query(search):
    url = ('https://commons.wikimedia.org/w/api.php?action=query&generator=search'
           '&gsrsearch=' + urllib.parse.quote(search) +
           '&gsrnamespace=6&gsrlimit=10&prop=imageinfo&iiprop=url|size&iiurlwidth=1200&format=json')
    request = urllib.request.Request(url, headers={'User-Agent': 'GrimReadme/1.0 (contact: local)'})
    data = json.load(urllib.request.urlopen(request, timeout=30))
    for page in data.get('query', {}).get('pages', {}).values():
        info = page.get('imageinfo', [{}])[0]
        print(page['title'], info.get('width'), info.get('height'), info.get('thumburl') or info.get('url'))


print('BIRD')
query('crested myna branch')
print('WOMAN')
query('portrait young woman pearl necklace painting')
