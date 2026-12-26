package velrondevs.tacz.guns.datagen.providers.lang;

import velrondevs.tacz.guns.GunMod;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

/** Base of the language files, one subclass per locale. */
public abstract class TaczLanguageProvider extends LanguageProvider {
    protected TaczLanguageProvider(PackOutput output, String locale) {
        super(output, GunMod.MOD_ID, locale);
    }

    public static void addAll(DataGenerator generator, boolean run) {
        PackOutput output = generator.getPackOutput();
        generator.addProvider(run, new LangCaEs(output));
        generator.addProvider(run, new LangDaDk(output));
        generator.addProvider(run, new LangDeDe(output));
        generator.addProvider(run, new LangEnUs(output));
        generator.addProvider(run, new LangEsEs(output));
        generator.addProvider(run, new LangEuEs(output));
        generator.addProvider(run, new LangFrFr(output));
        generator.addProvider(run, new LangIdId(output));
        generator.addProvider(run, new LangItIt(output));
        generator.addProvider(run, new LangJaJp(output));
        generator.addProvider(run, new LangKoKr(output));
        generator.addProvider(run, new LangPlPl(output));
        generator.addProvider(run, new LangPtBr(output));
        generator.addProvider(run, new LangRuRu(output));
        generator.addProvider(run, new LangThTh(output));
        generator.addProvider(run, new LangTrTrHyphen(output));
        generator.addProvider(run, new LangTrTr(output));
        generator.addProvider(run, new LangUkUa(output));
        generator.addProvider(run, new LangViVn(output));
        generator.addProvider(run, new LangZhCn(output));
        generator.addProvider(run, new LangZhTw(output));
    }
}
