package org.onebillion.media;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import com.yandex.metrica.YandexMetrica;

import org.danakapp.danak.core.Constants;
import org.danakapp.danak.core.asset.AssetUtils;
import org.onebillion.model.OB_MutFloat;
import org.onebillion.utils.ConfigManager;
import org.onebillion.utils.OBLogger;
import org.onebillion.utils.OBUtils;
import org.onebillion.widget.OBGroup;
import org.onebillion.widget.OBImage;
import org.onebillion.xml.OBXMLManager;
import org.onebillion.xml.OBXMLNode;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Created by alan on 11/11/15.
 */
public class OBImageManager
{
    public static int MAX_SVG_CACHE_COUNT = 32;
    protected static OBImageManager _sharedImageManager;
    public Map<String, OBXMLNode> svgCacheDict;
    public List<OBXMLNode> svgCacheList;
    public OBImageManager ()
    {
        svgCacheDict = new HashMap<String, OBXMLNode>();
        svgCacheList = new ArrayList<>();
    }

    public static OBImageManager sharedImageManager ()
    {
        if (_sharedImageManager == null)
            _sharedImageManager = new OBImageManager();
        return _sharedImageManager;
    }


    public String getImgPath (String imageName)
    {
        for (String imageSuffix : ConfigManager.getInstance().getImageExtensions())
        {
            for (String path : ConfigManager.getInstance().getInternalImageSearchPaths())
            {
                String fullPath = path + "/" + imageName + "." + imageSuffix;
                if (AssetUtils.INSTANCE.isFileExistsAtPath(fullPath))
                    return fullPath;
            }
        }
        YandexMetrica.reportError(
                Constants.ASSET_FILE_NOT_FOUND_ERROR,
                imageName,
                new Exception(imageName + " not found."));
        return "placeholders/placeholder_png_jpg.png";
    }

    public String getVectorPath (String imageName)
    {
        for (String suffix : ConfigManager.getInstance().getVectorExtensions())
        {
            for (String path : ConfigManager.getInstance().getInternalVectorSearchPaths())
            {
                String fullPath = path + "/" + imageName + "." + suffix;
                if (AssetUtils.INSTANCE.isFileExistsAtPath(fullPath)) return fullPath;
            }
        }
        //
        return null;
    }

    static boolean HighResPath(String path)
    {
        path = OBUtils.stringByDeletingLastPathComponent(path);
        String last = OBUtils.lastPathComponent(path);
        if(last.equals("shared_4"))
            return true;
        return false;
    }

    public Bitmap bitmapForName (String imageName, OB_MutFloat scale)
    {
        String path = getImgPath(imageName);
        if (path == null)
            return null;
        Bitmap b;
        scale.value = 1.0f;
        BitmapFactory.Options opt = new BitmapFactory.Options();
        opt.inScaled = false;
        b = BitmapFactory.decodeStream(AssetUtils.INSTANCE.getInputStreamForPath(path), null, opt);
        if (HighResPath(path))
            scale.value = 2.0f;
//        try
//        {
//            b = BitmapFactory.decodeStream(MainActivity.mainActivity.getAssets().open(path), null, opt);
//        }
//        catch (IOException e)
//        {
//            return null;
//        }
        return b;
    }

    public Bitmap bitmapForPath (String imagePath,OB_MutFloat scale)
    {
        if (imagePath == null)
            return null;
        Bitmap b;
        scale.value = 1.0f;
        BitmapFactory.Options opt = new BitmapFactory.Options();
        opt.inScaled = false;
        b = BitmapFactory.decodeStream(AssetUtils.INSTANCE.getInputStreamForPath(imagePath), null, opt);
        if (HighResPath(imagePath))
            scale.value = 2.0f;
        return b;
    }

    public OBImage imageForName (String imageName)
    {
        OB_MutFloat fileScale = new OB_MutFloat(1.0f);
        Bitmap b = bitmapForName(imageName,fileScale);
        if (b != null)
        {
            OBImage im = new OBImage(b);
            int w = b.getWidth();
            int h = b.getHeight();
            im.setBounds(0, 0, w, h);
            im.setIntrinsicScale(fileScale.value);
            return im;
        }
        return null;
    }

    public OBImage imageForPath (String imagePath)
    {
        OB_MutFloat fileScale = new OB_MutFloat(1.0f);
        Bitmap b = bitmapForPath(imagePath,fileScale);
        if (b != null)
        {
            OBImage im = new OBImage(b);
            int w = b.getWidth();
            int h = b.getHeight();
            im.setBounds(0, 0, w, h);
            im.setIntrinsicScale(fileScale.value);
            return im;
        }
        return null;
    }

    public OBXMLNode svgXMLNodeForName (String name)
    {
        OBXMLNode svgnode = svgCacheDict.get(name);
        if (svgnode == null)
        {
            String path = getVectorPath(name);
            OBXMLManager xmlManager = new OBXMLManager();
            try
            {
                InputStream is = AssetUtils.INSTANCE.getInputStreamForPath(path);
                svgnode = xmlManager.parseFile(is).get(0);
                if (svgnode == null)
                    return null;
                svgCacheDict.put(name, svgnode);
            }
            catch (Exception e)
            {
                OBLogger.log("unable to retrieve SVG:" + name);
                e.printStackTrace();
                return null;
            }
        }
        svgCacheList.remove(svgnode);
        svgCacheList.add(svgnode);
        if (svgCacheList.size() >= MAX_SVG_CACHE_COUNT)
        {
            OBXMLNode firstobj = svgCacheList.get(0);
            svgCacheList.remove(0);
            Set<String> s = new HashSet<>(svgCacheDict.keySet());
            for (String k : s)
                if (svgCacheDict.get(k) == firstobj)
                    svgCacheDict.remove(k);
        }
        return svgnode;
    }

    public OBGroup groupForSVGName (String name)
    {
        OBXMLNode svgnode = svgXMLNodeForName(name);
        if (svgnode == null)
            return null;

        OBGroup g = OBGroup.groupFromSVGXML(svgnode);

        return g;
    }

    public OBGroup vectorForName (String name)
    {
        return groupForSVGName(name);
    }

    public void clearCaches()
    {
        svgCacheDict.clear();
        svgCacheList.clear();
    }

}
