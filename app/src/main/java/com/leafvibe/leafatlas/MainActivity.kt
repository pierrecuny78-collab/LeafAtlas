package com.leafvibe.leafatlas
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private data class Entry(val title:String,val section:String,val detail:String)
private val atlas = listOf(
 Entry("Afrique","Continents","54 pays, grandes régions, reliefs et climats."),
 Entry("Amérique du Nord","Continents","Pays, capitales, grands lacs et chaînes montagneuses."),
 Entry("Amérique du Sud","Continents","Amazonie, Andes, bassins fluviaux et États."),
 Entry("Asie","Continents","Régions, pays, capitales et grands ensembles physiques."),
 Entry("Europe","Continents","Pays, capitales, frontières et régions."),
 Entry("Océanie","Continents","Australie, Nouvelle-Zélande et archipels du Pacifique."),
 Entry("Antarctique","Continents","Continent polaire austral, couvert en grande partie de glace et sans population permanente."),
 Entry("Océans","Géographie physique","Pacifique, Atlantique, Indien, Arctique et Austral."),
 Entry("Reliefs","Géographie physique","Montagnes, plaines, plateaux et grandes chaînes."),
 Entry("Climats","Géographie physique","Zones climatiques, saisons et facteurs géographiques."),
 Entry("Capitales","Repères","Capitales nationales et localisation à apprendre."),
 Entry("France","Pays","Europe occidentale • capitale : Paris • territoire métropolitain et outre-mer."),
 Entry("Allemagne","Pays","Europe centrale • capitale : Berlin • pays fédéral."),
 Entry("Italie","Pays","Europe méridionale • capitale : Rome • péninsule méditerranéenne."),
 Entry("Japon","Pays","Asie orientale • capitale : Tokyo • archipel du Pacifique."),
 Entry("Brésil","Pays","Amérique du Sud • capitale : Brasília • grand pays lusophone."),
 Entry("Canada","Pays","Amérique du Nord • capitale : Ottawa • deux langues officielles au niveau fédéral."),
 Entry("Égypte","Pays","Afrique du Nord-Est • capitale : Le Caire • vallée du Nil.")
)
class MainActivity:ComponentActivity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{AtlasHome()}}}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun AtlasHome(){
 var query by remember{mutableStateOf("")}; var section by remember{mutableStateOf("Tout")}; var selected by remember{mutableStateOf<Entry?>(null)}; val context=androidx.compose.ui.platform.LocalContext.current; val prefs=remember{context.getSharedPreferences("leaf_atlas",0)}; var favorites by remember{mutableStateOf(prefs.getStringSet("favorites", emptySet())?.toSet()?: emptySet())}; var tab by remember{mutableStateOf("Explorer")}
 val sections=listOf("Tout","Continents","Géographie physique","Repères","Pays")
 val filtered=atlas.filter{(section=="Tout"||it.section==section)&&(it.title.contains(query,true)||it.detail.contains(query,true))}
 MaterialTheme(colorScheme=lightColorScheme(primary=androidx.compose.ui.graphics.Color(0xFF287C63))){
 Scaffold(topBar={TopAppBar(title={Column { Text("LeafAtlas"); Text("LeafWorld • Atlas mondial", style=MaterialTheme.typography.labelSmall) }})}){padding->
 LazyColumn(Modifier.fillMaxSize().padding(padding).padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
 item{Text("Le monde à explorer",style=MaterialTheme.typography.headlineSmall);Text("Repères géographiques, continents et connaissances du monde. Bibliothèque de départ utilisable hors connexion.",style=MaterialTheme.typography.bodyMedium)}
 item{Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf("Explorer","Favoris","Quiz").forEach{FilterChip(selected=tab==it,onClick={tab=it},label={Text(it)})}}}
 if(tab=="Quiz"){item{QuizPanel("Quiz géographique",listOf(QuizQuestion("Combien de continents sont présentés ?","7",listOf("5","6","7")),QuizQuestion("Quelle est la capitale de la France ?","Paris",listOf("Lyon","Paris","Marseille")),QuizQuestion("Quel océan est le plus vaste ?","Pacifique",listOf("Atlantique","Indien","Pacifique")),QuizQuestion("Sur quel continent se trouve le Brésil ?","Amérique du Sud",listOf("Afrique","Amérique du Sud","Asie")),QuizQuestion("Quelle est la capitale du Japon ?","Tokyo",listOf("Kyoto","Tokyo","Osaka"))),prefs)}} else{
 item{OutlinedTextField(query,{query=it},Modifier.fillMaxWidth(),label={Text("Rechercher un lieu ou une notion")},singleLine=true)}
 item{androidx.compose.foundation.lazy.LazyRow(horizontalArrangement=Arrangement.spacedBy(6.dp)){items(sections){s->FilterChip(selected=section==s,onClick={section=s},label={Text(s)})}}}
 val shown=if(tab=="Favoris")filtered.filter{favorites.contains(it.title)} else filtered
 items(shown){entry->ElevatedCard(onClick={selected=entry},modifier=Modifier.fillMaxWidth()){Row(Modifier.padding(14.dp),horizontalArrangement=Arrangement.SpaceBetween){Column(Modifier.weight(1f)){Text(entry.title,style=MaterialTheme.typography.titleMedium);Text(entry.section,style=MaterialTheme.typography.labelMedium);Text(entry.detail,style=MaterialTheme.typography.bodySmall)};TextButton(onClick={favorites=if(favorites.contains(entry.title))favorites-entry.title else favorites+entry.title; prefs.edit().putStringSet("favorites",favorites).apply()}){Text(if(favorites.contains(entry.title))"★" else "☆")}}}}
 if(shown.isEmpty())item{Text("Aucun résultat. Essaie un autre terme ou retire le filtre.")}
 }
 selected?.let{entry->item{ElevatedCard{Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text(entry.title,style=MaterialTheme.typography.titleLarge);Text(entry.section,style=MaterialTheme.typography.labelMedium);Text(entry.detail);Text("À enrichir : carte interactive, pays associés, capitale, population, drapeau, sources et quiz dédiés.");OutlinedButton(onClick={selected=null}){Text("Fermer la fiche")}}}}}
 }
 }}
}


private data class QuizQuestion(val prompt:String,val answer:String,val choices:List<String>)
@Composable
private fun QuizPanel(title:String,questions:List<QuizQuestion>,prefs:android.content.SharedPreferences){
 var index by remember{mutableStateOf(0)}
 var score by remember{mutableStateOf(0)}
 var selected by remember{mutableStateOf("")}
 Column(verticalArrangement=Arrangement.spacedBy(10.dp)){
  Text(title,style=MaterialTheme.typography.titleLarge)
  if(index<questions.size){
   val question=questions[index]
   Text("Question ${index+1} / ${questions.size}")
   Text(question.prompt)
   question.choices.forEach{choice->
    Row{
     RadioButton(selected=selected==choice,onClick={selected=choice})
     Text(choice,Modifier.padding(top=12.dp))
    }
   }
   if(selected.isNotEmpty()){
    Text(if(selected==question.answer)"Bonne réponse !" else "Réponse attendue : ${question.answer}")
    Button(onClick={
     val updated=score+(if(selected==question.answer)1 else 0)
     score=updated
     prefs.edit().putInt("best_quiz",maxOf(prefs.getInt("best_quiz",0),updated)).apply()
     selected=""
     index++
    }){
     Text(if(index==questions.lastIndex)"Voir le résultat" else "Question suivante")
    }
   }
  }else{
   Text("Résultat : $score / ${questions.size}",style=MaterialTheme.typography.headlineSmall)
   Text("Meilleur score : ${prefs.getInt("best_quiz",0)} / ${questions.size}")
   Button(onClick={index=0;score=0;selected=""}){Text("Recommencer")}
  }
 }
}
